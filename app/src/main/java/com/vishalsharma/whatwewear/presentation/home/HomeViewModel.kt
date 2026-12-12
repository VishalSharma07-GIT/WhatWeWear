package com.vishalsharma.whatwewear.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vishalsharma.whatwewear.data.mapper.toDomain
import com.vishalsharma.whatwewear.data.remote.model.WearLogDto
import com.vishalsharma.whatwewear.data.repository.WardrobeRepository
import com.vishalsharma.whatwewear.data.weather.WeatherInfo
import com.vishalsharma.whatwewear.data.weather.WeatherRepository
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.utils.hasSeason
import com.vishalsharma.whatwewear.utils.isNotWornLately
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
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

private val TOP_WORDS = listOf(
    "t-shirt", "tshirt", "tee", "shirt", "polo", "hoodie",
    "sweater", "sweatshirt", "kurta", "blouse"
)
private val BOTTOM_WORDS = listOf(
    "jeans", "trouser", "pants", "shorts", "skirt",
    "chino", "legging", "jogger", "cargo"
)

// The category used for outfits: trusts the saved category unless the type or name clearly says otherwise
private fun slotOf(item: ClothingItem): String {
    val text = "${item.type} ${item.name}".lowercase()
    val saysTop = TOP_WORDS.any { text.contains(it) }
    val saysBottom = BOTTOM_WORDS.any { text.contains(it) }
    return when {
        item.category.equals("Bottoms", true) && saysTop && !saysBottom -> "Tops"
        item.category.equals("Tops", true) && saysBottom && !saysTop -> "Bottoms"
        else -> item.category
    }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val wardrobeRepository: WardrobeRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val clothes = MutableStateFlow<List<ClothingItem>?>(null) // null = still loading
    private val wearLogs = MutableStateFlow<List<WearLogDto>>(emptyList())
    private val loadFailed = MutableStateFlow(false)
    private val shuffleCount = MutableStateFlow(0)
    private val today = MutableStateFlow(LocalDate.now())
    private val weather = MutableStateFlow<WeatherInfo?>(null)

    private val data = combine(clothes, wearLogs, loadFailed) { c, l, f -> Triple(c, l, f) }
    private val extras = combine(shuffleCount, today, weather) { s, d, w -> Triple(s, d, w) }

    val uiState: StateFlow<HomeUiState> = combine(data, extras) { d, e ->
        buildState(d.first, d.second, d.third, e.first, e.second, e.third)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            wardrobeRepository.observeClothing()
                .catch {
                    loadFailed.value = true
                    clothes.value = emptyList()
                }
                .collect { dtos ->
                    clothes.value = dtos.map { it.toDomain() }
                    loadFailed.value = false
                }
        }
        viewModelScope.launch {
            wardrobeRepository.observeWearLog()
                .catch { /* the wear log is optional: Home still works without it */ }
                .collect { wearLogs.value = it }
        }
    }

    fun hasLocationPermission() = weatherRepository.hasLocationPermission()
    fun askedForLocation() = weatherRepository.askedForPermission
    fun markAskedForLocation() {
        weatherRepository.askedForPermission = true
    }

    fun refreshWeather() {
        viewModelScope.launch {
            weatherRepository.current()?.let { weather.value = it }
        }
    }

    // Called whenever the app comes back to the screen
    fun onResume() {
        val now = LocalDate.now()
        if (now != today.value) today.value = now
        if (weatherRepository.hasLocationPermission()) refreshWeather()
    }

    fun shuffle() {
        shuffleCount.value += 1
    }

    // Logs the outfit shown on screen as today's outfit
    fun wearThis(onResult: (Boolean) -> Unit) {
        val state = uiState.value
        if (state.wornToday || state.outfit.isEmpty()) return
        val items = clothes.value.orEmpty()
        val ids = state.outfit.map { it.id }.filter { id -> items.any { it.id == id } }
        if (ids.isEmpty()) return

        val now = System.currentTimeMillis()
        val lastWornById = ids.associateWith { id ->
            maxOf(items.first { it.id == id }.lastWornAt, now)
        }
        viewModelScope.launch {
            try {
                // Offline, the server answers late. The change is kept on the phone and syncs later.
                withTimeoutOrNull(SAVE_WAIT_MS) {
                    wardrobeRepository.markWorn(ids, "", today.value.toString(), now, lastWornById)
                    true
                }
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    // Removes today's log and takes one off each piece's wear count
    fun unwearToday(onResult: (Boolean) -> Unit) {
        val dateKey = today.value.toString()
        val log = wearLogs.value.firstOrNull { it.date == dateKey } ?: return
        val items = clothes.value.orEmpty()
        val remaining = wearLogs.value.filter { it.date != dateKey }

        val updates = log.itemIds.mapNotNull { id ->
            val item = items.firstOrNull { it.id == id } ?: return@mapNotNull null // piece was deleted
            val lastWorn = remaining.filter { id in it.itemIds }.maxOfOrNull { it.wornAt } ?: 0L
            id to Pair(maxOf(0, item.wearCount - 1), lastWorn)
        }.toMap()

        viewModelScope.launch {
            try {
                withTimeoutOrNull(SAVE_WAIT_MS) {
                    wardrobeRepository.unmarkWorn(dateKey, updates)
                    true
                }
                onResult(true)
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    private fun buildState(
        items: List<ClothingItem>?,
        logs: List<WearLogDto>,
        failed: Boolean,
        shuffle: Int,
        day: LocalDate,
        weatherNow: WeatherInfo?
    ): HomeUiState {
        val all = items.orEmpty()
        val dateText = day.format(DateTimeFormatter.ofPattern("EEEE d MMM", Locale.getDefault()))
        val dateLine = if (weatherNow != null) {
            "$dateText, ${weatherNow.label}, ${weatherNow.tempC}°"
        } else dateText
        val header = HomeUiState(
            loadFailed = failed,
            greeting = greeting(),
            dateLine = dateLine,
            itemCount = all.size
        )
        if (items == null) return header.copy(mode = HomeMode.Loading)
        if (all.isEmpty()) return header.copy(mode = HomeMode.Empty)

        val todayKey = day.toString()
        val todayLog = logs.firstOrNull { it.date == todayKey }
        val wornOutfit = todayLog?.itemIds.orEmpty()
            .mapNotNull { id -> all.firstOrNull { it.id == id } }
        val wornToday = wornOutfit.isNotEmpty()

        val season = seasonFor(day.monthValue)
        val outfit = if (wornToday) wornOutfit
        else suggestOutfit(all, day.dayOfYear + shuffle * 5, weatherNow?.tempC, season)

        // Outfit ideas need a top, bottoms and shoes. A dress counts as both a top and bottoms.
        val hasTop = all.any {
            slotOf(it).let { s -> s.equals("Tops", true) || s.equals("Dresses", true) }
        }
        val hasBottom = all.any {
            slotOf(it).let { s -> s.equals("Bottoms", true) || s.equals("Dresses", true) }
        }
        val hasShoes = all.any { slotOf(it).equals("Shoes", true) }

        val ready = hasTop && hasBottom && hasShoes && outfit.size >= 2
        if (!ready) {
            return header.copy(
                mode = HomeMode.Building,
                needsMoreTitle = "Add a top, bottoms and shoes to see outfit ideas.",
                hasTop = hasTop,
                hasBottom = hasBottom,
                hasShoes = hasShoes,
                progressFilled = listOf(hasTop, hasBottom, hasShoes).count { it },
                allItems = all.sortedByDescending { it.createdAt }
            )
        }

        val now = System.currentTimeMillis()
        val monthNow = YearMonth.from(day)
        val wornThisMonth = logs
            .filter { runCatching { YearMonth.from(LocalDate.parse(it.date)) == monthNow }.getOrDefault(false) }
            .flatMap { it.itemIds }
            .distinct()
            .count { id -> all.any { it.id == id } }
        val notWorn = all.filter { it.isNotWornLately(now) }
        val statsLine = listOf(
            if (all.size == 1) "1 item" else "${all.size} items",
            "$wornThisMonth worn this month",
            "${notWorn.size} not worn lately"
        ).joinToString(" · ")

        return header.copy(
            mode = HomeMode.Ready,
            outfit = outfit,
            outfitTitle = outfit.mapIndexed { index, item ->
                if (index == 0) item.name else item.name.replaceFirstChar { it.lowercase() }
            }.joinToString(", "),
            outfitReason = reasonFor(outfit, logs, todayKey, wornToday, weatherNow, season),
            wornToday = wornToday,
            statsLine = statsLine,
            notWorn = notWorn.sortedBy { if (it.lastWornAt > 0) it.lastWornAt else it.createdAt },
            recent = all.sortedByDescending { it.createdAt }.take(10),
            allItems = all
        )
    }

    // Picks a top and bottom (or a dress), shoes and one extra piece. Pieces that fit the
    // temperature or season come first, and pieces you have not worn lately come before the rest.
    private fun suggestOutfit(
        clothes: List<ClothingItem>,
        seed: Int,
        tempC: Int?,
        season: String
    ): List<ClothingItem> {
        if (clothes.isEmpty()) return emptyList()

        val wantedSeasons = when {
            tempC == null -> listOf(season)
            tempC >= 28 -> listOf("Summer")
            tempC >= 22 -> listOf("Summer", "Spring")
            tempC >= 15 -> listOf("Spring", "Autumn")
            tempC >= 8 -> listOf("Autumn", "Winter")
            else -> listOf("Winter")
        }

        fun score(item: ClothingItem): Int = when {
            item.season.isBlank() -> 1
            wantedSeasons.any { item.hasSeason(it) } -> 3
            else -> 0
        }

        fun candidates(category: String): List<ClothingItem> {
            val ranked = clothes
                .filter { slotOf(it).equals(category, ignoreCase = true) }
                .sortedWith(compareBy<ClothingItem>({ -score(it) }, { it.lastWornAt }, { it.id }))
            if (ranked.isEmpty()) return ranked
            val best = score(ranked.first())
            return ranked.filter { score(it) >= best - 1 }.take(4)
        }

        fun List<ClothingItem>.pick(index: Int): ClothingItem? =
            if (isEmpty()) null else this[Math.floorMod(index, size)]

        val tops = candidates("Tops")
        val bottoms = candidates("Bottoms")
        val dresses = candidates("Dresses")
        val shoes = candidates("Shoes")
        val outerwear = candidates("Outerwear")
        val accessories = candidates("Accessories")

        val result = mutableListOf<ClothingItem>()
        val useDress = dresses.isNotEmpty() &&
                (tops.isEmpty() || bottoms.isEmpty() || Math.floorMod(seed, 3) == 2)

        if (useDress) {
            dresses.pick(seed)?.let { result.add(it) }
        } else {
            tops.pick(seed)?.let { result.add(it) }
            bottoms.pick(seed + 1)?.let { result.add(it) }
        }
        shoes.pick(seed)?.let { result.add(it) }
        if (result.size < 3) {
            (accessories.pick(seed) ?: outerwear.pick(seed))?.let { result.add(it) }
        }
        return result.distinctBy { it.id }
    }

    private fun reasonFor(
        outfit: List<ClothingItem>,
        logs: List<WearLogDto>,
        todayKey: String,
        wornToday: Boolean,
        weatherNow: WeatherInfo?,
        season: String
    ): String {
        val weatherPhrase = weatherNow?.let { tempPhrase(it.tempC) }
            ?: "Right for ${season.lowercase()}"

        val historyPhrase = if (wornToday) {
            "You are wearing this today."
        } else {
            val ids = outfit.map { it.id }.toSet()
            val previous = logs
                .filter { it.date != todayKey && it.itemIds.toSet() == ids }
                .maxByOrNull { it.date }
            if (previous != null) {
                val date = runCatching {
                    LocalDate.parse(previous.date)
                        .format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
                }.getOrDefault("")
                if (date.isNotBlank()) "You wore this mix on $date." else "You have worn this mix before."
            } else {
                "You have not worn this mix before."
            }
        }
        return "$weatherPhrase. $historyPhrase"
    }

    private fun tempPhrase(temp: Int) = when {
        temp >= 32 -> "Very light for $temp°"
        temp >= 24 -> "Light for $temp°"
        temp >= 16 -> "Mild at $temp°"
        temp >= 8 -> "Cool at $temp°"
        else -> "Cold at $temp°"
    }

    private fun seasonFor(month: Int) = when (month) {
        in 3..5 -> "Spring"
        in 6..8 -> "Summer"
        in 9..11 -> "Autumn"
        else -> "Winter"
    }

    private fun greeting(): String = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }
}