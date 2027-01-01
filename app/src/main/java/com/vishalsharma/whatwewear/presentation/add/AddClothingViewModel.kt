package com.vishalsharma.whatwewear.presentation.add

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vishalsharma.whatwewear.ai.AiClothingAnalyzer
import com.vishalsharma.whatwewear.ai.AiClothingResult
import com.vishalsharma.whatwewear.ai.GarmentExtractor
import com.vishalsharma.whatwewear.ai.UnreadablePhotoException
import com.vishalsharma.whatwewear.ai.isNetworkError
import com.vishalsharma.whatwewear.data.repository.WardrobeRepository
import com.vishalsharma.whatwewear.data.usage.UsageRepository
import com.vishalsharma.whatwewear.data.usage.UsageView
import com.vishalsharma.whatwewear.utils.ImageCompressor
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.ceil
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class FailReason(val message: String, val canRetry: Boolean) {
    Offline("No internet. Check your connection and try again.", true),
    NotClothing("We couldn't find clothing in this photo. Try a clearer photo of one piece.", false),
    BadPhoto("We couldn't open this photo. Choose a different one.", false),
    Busy("The AI is busy right now. Fill in the details, or try again in a minute.", true),
    Other("We couldn't read the photo. Fill in the details.", true),

    // Fair-use limits. The detail text with the exact date or time is added when it happens.
    DayLimit("You've used today's smart reads. Fill in the details yourself.", false),
    WeekLimit("You've used this week's smart reads. Fill in the details yourself.", false),
    AddLimit("You've reached this week's limit for adding items.", false),
    TotalCap("Your wardrobe has reached its limit.", false);

    // These two stop the item from being saved at all
    val blocksSaving: Boolean get() = this == AddLimit || this == TotalCap
}

sealed interface AnalyzeState {
    object Idle : AnalyzeState
    object Loading : AnalyzeState
    data class Done(val result: AiClothingResult, val cleanImage: String?) : AnalyzeState

    // cleanImage: the garment with its background removed, when we could still make it
    // detail: a longer message that replaces the reason's short message
    data class Failed(
        val reason: FailReason,
        val cleanImage: String? = null,
        val detail: String? = null
    ) : AnalyzeState
}

@HiltViewModel
class AddClothingViewModel @Inject constructor(
    private val analyzer: AiClothingAnalyzer,
    private val extractor: GarmentExtractor,
    private val usageRepository: UsageRepository,
    private val wardrobeRepository: WardrobeRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AnalyzeState>(AnalyzeState.Idle)
    val state: StateFlow<AnalyzeState> = _state.asStateFlow()

    // What the person has left: shown as a small counter on the add screen
    private val _usage = MutableStateFlow<UsageView?>(null)
    val usage: StateFlow<UsageView?> = _usage.asStateFlow()

    private var job: Job? = null

    fun analyze(uri: Uri) {
        // Only one photo is read at a time. Choosing another photo stops the first one.
        job?.cancel()
        job = viewModelScope.launch {
            _state.value = AnalyzeState.Loading
            _state.value = run(uri)
        }
    }

    private suspend fun run(uri: Uri): AnalyzeState {
        val usage = usageRepository.view()
        _usage.value = usage

        // 1. Limits that stop the item completely
        if (usage.addsLeftWeek <= 0) {
            return AnalyzeState.Failed(
                FailReason.AddLimit,
                detail = "You've added ${usage.limits.addPerWeek} items this week. " +
                        "You can add more on ${dateText(usage.weekResetsAtMs)}."
            )
        }
        val cap = usage.limits.totalCap
        if (cap > 0) {
            val count = withTimeoutOrNull(3000) { wardrobeRepository.observeClothing().first().size }
            if (count != null && count >= cap) {
                return AnalyzeState.Failed(
                    FailReason.TotalCap,
                    detail = "Your wardrobe has reached the limit of $cap items. " +
                            "Delete an item to add a new one."
                )
            }
        }

        var bitmap: Bitmap? = null
        try {
            val loaded = withContext(Dispatchers.IO) { analyzer.loadBitmap(uri) }
            bitmap = loaded

            // 2. Out of smart reads: still cut out the garment, the person types the details
            if (usage.aiLeft <= 0) {
                val weekOut = usage.aiLeftWeek <= 0
                return AnalyzeState.Failed(
                    reason = if (weekOut) FailReason.WeekLimit else FailReason.DayLimit,
                    cleanImage = cutout(uri, emptyList()),
                    detail = if (weekOut) {
                        "You've used this week's ${usage.limits.aiPerWeek} smart reads. " +
                                "They return on ${dateText(usage.weekResetsAtMs)}. " +
                                "Fill in the details yourself for now."
                    } else {
                        "You've used today's ${usage.limits.aiPerDay} smart reads. " +
                                "They return in ${hoursText(usage.dayResetsAtMs)}. " +
                                "Fill in the details yourself for now."
                    }
                )
            }

            // 3. Read the photo. Only a successful answer uses up one read.
            val result = analyzer.analyze(loaded)
            usageRepository.recordAiRead()
            _usage.value = usageRepository.view()

            if (!result.isClothing) return AnalyzeState.Failed(FailReason.NotClothing)

            // Cut out only the garment. If this fails, we still keep the AI result.
            return AnalyzeState.Done(result, cutout(uri, result.box))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("AiAnalyzer", "Analysis failed", e)
            val reason = reasonOf(e)
            // Even when the AI could not answer, the person still gets the cut-out picture
            val clean = if (reason == FailReason.BadPhoto) null
            else if (bitmap != null) cutout(uri, emptyList()) else null
            return AnalyzeState.Failed(reason, clean)
        }
    }

    // The garment with its background removed. It is cut from a bigger copy of the photo (1600 px)
    // than the one sent to the AI, so the picture stays sharp after it is cropped to the garment.
    private suspend fun cutout(uri: Uri, box: List<Int>): String? = try {
        val big = withContext(Dispatchers.IO) { analyzer.loadBitmap(uri, maxSize = 1600, quality = 90) }
        ImageCompressor.bitmapToDataUri(extractor.extractTransparent(big, box))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("AiAnalyzer", "Cutout failed", e)
        null
    }

    private fun reasonOf(e: Throwable): FailReason {
        val chain = generateSequence(e) { it.cause }.toList()
        val text = chain.joinToString(" ") { it.message.orEmpty() }.lowercase()
        return when {
            chain.any { it is UnreadablePhotoException } -> FailReason.BadPhoto
            e.isNetworkError() -> FailReason.Offline
            listOf("quota", "429", "exhausted", "rate limit", "overloaded", "high demand", "503", "unavailable")
                .any { it in text } -> FailReason.Busy
            else -> FailReason.Other
        }
    }

    private fun dateText(ms: Long): String =
        SimpleDateFormat("EEEE d MMM", Locale.getDefault()).format(Date(ms))

    private fun hoursText(ms: Long): String {
        val hours = ceil((ms - System.currentTimeMillis()) / 3_600_000.0).toInt().coerceAtLeast(1)
        return if (hours == 1) "about 1 hour" else "about $hours hours"
    }

    fun reset() {
        job?.cancel()
        _state.value = AnalyzeState.Idle
    }
}