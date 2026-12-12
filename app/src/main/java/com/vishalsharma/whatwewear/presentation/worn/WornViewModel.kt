package com.vishalsharma.whatwewear.presentation.worn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vishalsharma.whatwewear.data.mapper.toDomain
import com.vishalsharma.whatwewear.data.remote.model.WearLogDto
import com.vishalsharma.whatwewear.data.repository.WardrobeRepository
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val SAVE_WAIT_MS = 5000L
private const val WEEKS_BACK = 12
private const val MAX_PIECES_PER_DAY = 12
private const val RECENT_COUNT = 5

data class WornDay(
    val dateKey: String,
    val weekday: String,
    val dayNumber: Int,
    val monthLabel: String,
    val worn: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isFuture: Boolean
)

data class WornDetail(
    val dateKey: String,
    val title: String,
    val items: List<ClothingItem>,
    val message: String,
    val canRemove: Boolean,
    val canLog: Boolean
)

// One row of the "Recent wear" list
data class RecentWear(
    val dateKey: String,
    val title: String,
    val items: List<ClothingItem>
)

data class WornUiState(
    val isLoading: Boolean = true,
    val days: List<WornDay> = emptyList(),
    val todayIndex: Int = 0,
    val detail: WornDetail? = null,
    val statsLine: String = "",
    val mostWorn: List<ClothingItem> = emptyList(),
    val recent: List<RecentWear> = emptyList(),
    val allItems: List<ClothingItem> = emptyList()
)

// "Today", "Yesterday", "Tomorrow", or "Sat 12 Dec"
private fun dayTitle(date: LocalDate, today: LocalDate): String = when (date) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    today.plusDays(1) -> "Tomorrow"
    else -> date.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault()))
}

@HiltViewModel
class WornViewModel @Inject constructor(
    private val repository: WardrobeRepository
) : ViewModel() {

    private val clothes = MutableStateFlow<List<ClothingItem>?>(null) // null = still loading
    private val logs = MutableStateFlow<List<WearLogDto>>(emptyList())
    private val today = MutableStateFlow(LocalDate.now())
    private val selected = MutableStateFlow<LocalDate?>(null) // null = today

    val uiState: StateFlow<WornUiState> =
        combine(clothes, logs, today, selected) { items, wearLogs, day, picked ->
            build(items, wearLogs, day, picked)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WornUiState())

    init {
        viewModelScope.launch {
            repository.observeClothing()
                .catch { clothes.value = emptyList() }
                .collect { dtos -> clothes.value = dtos.map { it.toDomain() } }
        }
        viewModelScope.launch {
            repository.observeWearLog()
                .catch { /* the wear log is optional */ }
                .collect { logs.value = it }
        }
    }

    // Called whenever the app comes back to the screen
    fun onResume() {
        val now = LocalDate.now()
        if (now != today.value) {
            today.value = now
            selected.value = null
        }
    }

    fun selectDate(dateKey: String) {
        selected.value = runCatching { LocalDate.parse(dateKey) }.getOrNull()
    }

    fun selectToday() {
        selected.value = null
    }

    // Saves the pieces as what was worn on that day
    fun logDay(dateKey: String, ids: List<String>, onResult: (Boolean) -> Unit) {
        val items = clothes.value.orEmpty()
        val valid = ids.filter { id -> items.any { it.id == id } }.distinct().take(MAX_PIECES_PER_DAY)
        val day = runCatching { LocalDate.parse(dateKey) }.getOrNull()
        if (valid.isEmpty() || day == null || day.isAfter(today.value) ||
            logs.value.any { it.date == dateKey }
        ) {
            onResult(false)
            return
        }

        val wornAt = if (day == today.value) {
            System.currentTimeMillis()
        } else {
            day.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        // A piece's "last worn" never goes backwards when an older day is logged
        val lastWornById = valid.associateWith { id ->
            maxOf(items.first { it.id == id }.lastWornAt, wornAt)
        }

        viewModelScope.launch {
            try {
                // Offline, the server answers late. The change is kept on the phone and syncs later.
                withTimeoutOrNull(SAVE_WAIT_MS) {
                    repository.markWorn(valid, "", dateKey, wornAt, lastWornById)
                    true
                }
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    // Removes a day's log and takes one off each piece's wear count
    fun removeDay(dateKey: String, onResult: (Boolean) -> Unit) {
        val log = logs.value.firstOrNull { it.date == dateKey } ?: return
        val items = clothes.value.orEmpty()
        val remaining = logs.value.filter { it.date != dateKey }

        val updates = log.itemIds.mapNotNull { id ->
            val item = items.firstOrNull { it.id == id } ?: return@mapNotNull null // piece was deleted
            val lastWorn = remaining.filter { id in it.itemIds }.maxOfOrNull { it.wornAt } ?: 0L
            id to Pair(maxOf(0, item.wearCount - 1), lastWorn)
        }.toMap()

        viewModelScope.launch {
            try {
                withTimeoutOrNull(SAVE_WAIT_MS) {
                    repository.unmarkWorn(dateKey, updates)
                    true
                }
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    private fun build(
        items: List<ClothingItem>?,
        wearLogs: List<WearLogDto>,
        day: LocalDate,
        picked: LocalDate?
    ): WornUiState {
        if (items == null) return WornUiState(isLoading = true)

        val selectedDay = picked ?: day
        val thisMonday = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val start = thisMonday.minusWeeks(WEEKS_BACK.toLong())
        val end = thisMonday.plusDays(6)
        val loggedDates = wearLogs.map { it.date }.toSet()
        val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())

        val days = generateSequence(start) { it.plusDays(1) }
            .takeWhile { !it.isAfter(end) }
            .map { d ->
                WornDay(
                    dateKey = d.toString(),
                    weekday = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    dayNumber = d.dayOfMonth,
                    monthLabel = d.format(monthFormat),
                    worn = d.toString() in loggedDates,
                    isToday = d == day,
                    isSelected = d == selectedDay,
                    isFuture = d.isAfter(day)
                )
            }
            .toList()

        val log = wearLogs.firstOrNull { it.date == selectedDay.toString() }
        val wornItems = log?.itemIds.orEmpty().mapNotNull { id -> items.firstOrNull { it.id == id } }
        val detail = WornDetail(
            dateKey = selectedDay.toString(),
            title = dayTitle(selectedDay, day),
            items = wornItems,
            // One line only. When pieces are logged, the pictures say it already.
            message = when {
                log != null && wornItems.isNotEmpty() -> ""
                log != null -> "These pieces are no longer in your wardrobe."
                selectedDay.isAfter(day) -> "Nothing planned yet."
                else -> "Nothing logged yet."
            },
            canRemove = log != null,
            canLog = log == null && !selectedDay.isAfter(day) && items.isNotEmpty()
        )

        val recent = wearLogs
            .mapNotNull { entry ->
                val date = runCatching { LocalDate.parse(entry.date) }.getOrNull() ?: return@mapNotNull null
                val pieces = entry.itemIds.mapNotNull { id -> items.firstOrNull { it.id == id } }
                if (pieces.isEmpty()) null else Triple(date, entry.date, pieces)
            }
            .sortedByDescending { it.first }
            .take(RECENT_COUNT)
            .map { (date, key, pieces) -> RecentWear(key, dayTitle(date, day), pieces) }

        val month = YearMonth.from(day)
        val monthLogs = wearLogs.filter {
            runCatching { YearMonth.from(LocalDate.parse(it.date)) == month }.getOrDefault(false)
        }
        val piecesThisMonth = monthLogs.flatMap { it.itemIds }.distinct()
            .count { id -> items.any { it.id == id } }
        val statsLine = if (monthLogs.isEmpty()) {
            ""
        } else {
            (if (monthLogs.size == 1) "1 day this month" else "${monthLogs.size} days this month") +
                    " · " +
                    (if (piecesThisMonth == 1) "1 piece worn" else "$piecesThisMonth pieces worn")
        }

        return WornUiState(
            isLoading = false,
            days = days,
            todayIndex = days.indexOfFirst { it.isToday }.coerceAtLeast(0),
            detail = detail,
            statsLine = statsLine,
            mostWorn = items.filter { it.wearCount > 0 }.sortedByDescending { it.wearCount }.take(8),
            recent = recent,
            allItems = items.sortedByDescending { it.createdAt }
        )
    }
}