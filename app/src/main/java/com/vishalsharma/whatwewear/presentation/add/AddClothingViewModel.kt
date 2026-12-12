package com.vishalsharma.whatwewear.presentation.add

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vishalsharma.whatwewear.ai.AiClothingAnalyzer
import com.vishalsharma.whatwewear.ai.AiClothingResult
import com.vishalsharma.whatwewear.ai.GarmentExtractor
import com.vishalsharma.whatwewear.ai.UnreadablePhotoException
import com.vishalsharma.whatwewear.ai.isNetworkError
import com.vishalsharma.whatwewear.utils.ImageCompressor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

enum class FailReason(val message: String, val canRetry: Boolean) {
    Offline("No internet. Check your connection and try again.", true),
    NotClothing("We couldn't find clothing in this photo. Try a clearer photo of one piece.", false),
    BadPhoto("We couldn't open this photo. Choose a different one.", false),
    Busy("The AI is busy right now. Try again in a minute.", true),
    Other("We couldn't read the photo. Fill in the details.", true)
}

sealed interface AnalyzeState {
    object Idle : AnalyzeState
    object Loading : AnalyzeState
    data class Done(val result: AiClothingResult, val cleanImage: String?) : AnalyzeState
    data class Failed(val reason: FailReason) : AnalyzeState
}

@HiltViewModel
class AddClothingViewModel @Inject constructor(
    private val analyzer: AiClothingAnalyzer,
    private val extractor: GarmentExtractor
) : ViewModel() {

    private val _state = MutableStateFlow<AnalyzeState>(AnalyzeState.Idle)
    val state: StateFlow<AnalyzeState> = _state.asStateFlow()

    fun analyze(uri: Uri) {
        viewModelScope.launch {
            _state.value = AnalyzeState.Loading
            _state.value = try {
                val bitmap = withContext(Dispatchers.IO) { analyzer.loadBitmap(uri) }
                val result = analyzer.analyze(bitmap)

                if (!result.isClothing) {
                    AnalyzeState.Failed(FailReason.NotClothing)
                } else {
                    // Cut out only the garment. If this fails, we still keep the AI result.
                    val clean = try {
                        ImageCompressor.bitmapToDataUri(extractor.extractTransparent(bitmap, result.box))
                    } catch (e: Exception) {
                        Log.e("AiAnalyzer", "Cutout failed", e)
                        null
                    }
                    AnalyzeState.Done(result, clean)
                }
            } catch (e: Exception) {
                Log.e("AiAnalyzer", "Analysis failed", e)
                AnalyzeState.Failed(reasonOf(e))
            }
        }
    }

    private fun reasonOf(e: Throwable): FailReason {
        val chain = generateSequence(e) { it.cause }.toList()
        val text = chain.joinToString(" ") { it.message.orEmpty() }.lowercase()
        return when {
            chain.any { it is UnreadablePhotoException } -> FailReason.BadPhoto
            e.isNetworkError() -> FailReason.Offline
            listOf("quota", "429", "overloaded", "high demand", "503", "unavailable")
                .any { it in text } -> FailReason.Busy
            else -> FailReason.Other
        }
    }

    fun reset() {
        _state.value = AnalyzeState.Idle
    }
}