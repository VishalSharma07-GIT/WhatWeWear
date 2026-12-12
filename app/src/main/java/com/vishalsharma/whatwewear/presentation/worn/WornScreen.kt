package com.vishalsharma.whatwewear.presentation.worn

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.components.AppSheet
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.presentation.components.ThinIcons
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppText
import com.vishalsharma.whatwewear.utils.rememberImageModel
import com.vishalsharma.whatwewear.utils.tileColor
import com.vishalsharma.whatwewear.utils.wornLabel
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch

@Composable
fun WornScreen(
    onClothingClick: (String) -> Unit,
    viewModel: WornViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var confirmRemove by remember { mutableStateOf<WornDetail?>(null) }
    var pickerFor by remember { mutableStateOf<WornDetail?>(null) }
    var jumpRequested by remember { mutableStateOf(false) }

    fun saveResult(ok: Boolean) {
        if (!ok) {
            Toast.makeText(
                context,
                "Couldn't save. Check your connection and try again.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Refresh the date whenever the app comes back
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.onResume()
            awaitCancellation()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Worn",
            style = AppText.Display,
            color = AppColors.Ink,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .semantics { heading() }
        )
        Text(
            text = state.statsLine.ifBlank { "Mark outfits as worn to see them here." },
            style = AppText.Body,
            color = AppColors.Muted,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = AppColors.Ink) }
        } else {
            CalendarStrip(
                days = state.days,
                todayIndex = state.todayIndex,
                jumpRequested = jumpRequested,
                onJumpHandled = { jumpRequested = false },
                onSelect = viewModel::selectDate,
                onToday = viewModel::selectToday
            )

            state.detail?.let { detail ->
                Spacer(modifier = Modifier.height(16.dp))
                DayDetailPanel(
                    detail = detail,
                    onItemClick = onClothingClick,
                    onRemove = { confirmRemove = detail },
                    onAdd = { pickerFor = detail }
                )
            }

            if (state.recent.isNotEmpty()) {
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "Recent wear",
                    style = AppText.Section,
                    color = AppColors.Ink,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .semantics { heading() }
                )
                Spacer(modifier = Modifier.height(4.dp))
                state.recent.forEach { entry ->
                    RecentRow(
                        entry = entry,
                        onClick = {
                            viewModel.selectDate(entry.dateKey)
                            jumpRequested = true
                            scope.launch { scrollState.animateScrollTo(0) }
                        }
                    )
                }
            }

            if (state.mostWorn.isNotEmpty()) {
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "Most worn",
                    style = AppText.Section,
                    color = AppColors.Ink,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .semantics { heading() }
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.mostWorn, key = { it.id }) { item ->
                        MostWornTile(item = item, onClick = { onClothingClick(item.id) })
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    confirmRemove?.let { detail ->
        AlertDialog(
            onDismissRequest = { confirmRemove = null },
            containerColor = AppColors.Background,
            title = { Text("Unwear this day?", style = AppText.Headline, color = AppColors.Ink) },
            text = {
                Text(
                    "This removes the log for this day and takes one off the wear count of each piece.",
                    style = AppText.Body, color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = null
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.removeDay(detail.dateKey, ::saveResult)
                }) { Text("Yes, unwear", style = AppText.Button, color = AppColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = null }) {
                    Text("Cancel", style = AppText.Button, color = AppColors.Ink)
                }
            }
        )
    }

    pickerFor?.let { detail ->
        PickerSheet(
            title = detail.title,
            items = state.allItems,
            onDismiss = { pickerFor = null },
            onSave = { ids ->
                pickerFor = null
                viewModel.logDay(detail.dateKey, ids, ::saveResult)
            }
        )
    }
}

// Month name (tap to pick a month), week arrows, a "Today" chip, and a strip of days
@Composable
private fun CalendarStrip(
    days: List<WornDay>,
    todayIndex: Int,
    jumpRequested: Boolean,
    onJumpHandled: () -> Unit,
    onSelect: (String) -> Unit,
    onToday: () -> Unit
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (todayIndex - 3).coerceAtLeast(0)
    )
    val scope = rememberCoroutineScope()
    val firstVisible by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    val monthLabel = days.getOrNull(firstVisible + 3)?.monthLabel
        ?: days.getOrNull(todayIndex)?.monthLabel.orEmpty()
    val months = days.map { it.monthLabel }.distinct()
    val todaySelected = days.getOrNull(todayIndex)?.isSelected == true
    val selectedIndex = days.indexOfFirst { it.isSelected }
    var showMonths by remember { mutableStateOf(false) }

    // When a day is picked from "Recent wear", bring it into view
    LaunchedEffect(jumpRequested, selectedIndex) {
        if (jumpRequested && selectedIndex >= 0) {
            listState.animateScrollToItem((selectedIndex - 3).coerceAtLeast(0))
            onJumpHandled()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button, onClickLabel = "Choose a month") { showMonths = true },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = monthLabel,
                style = AppText.Section,
                color = AppColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(ThinIcons.ChevronDown, contentDescription = null, tint = AppColors.Ink)
        }
        IconButton(onClick = {
            scope.launch {
                listState.animateScrollToItem((listState.firstVisibleItemIndex - 7).coerceAtLeast(0))
            }
        }) {
            Icon(ThinIcons.ChevronLeft, contentDescription = "Previous week", tint = AppColors.Ink)
        }
        IconButton(onClick = {
            scope.launch {
                listState.animateScrollToItem(
                    (listState.firstVisibleItemIndex + 7).coerceAtMost(days.lastIndex.coerceAtLeast(0))
                )
            }
        }) {
            Icon(ThinIcons.ChevronRight, contentDescription = "Next week", tint = AppColors.Ink)
        }
        if (!todaySelected) {
            val shape = RoundedCornerShape(4.dp)
            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .heightIn(min = 48.dp)
                    .clip(shape)
                    .border(1.dp, AppColors.Border, shape)
                    .clickable(role = Role.Button) {
                        onToday()
                        scope.launch { listState.animateScrollToItem((todayIndex - 3).coerceAtLeast(0)) }
                    }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Today", style = AppText.Button, color = AppColors.Ink)
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(days, key = { it.dateKey }) { day ->
            DayColumn(day = day, onClick = { onSelect(day.dateKey) })
        }
    }

    if (showMonths) {
        AlertDialog(
            onDismissRequest = { showMonths = false },
            containerColor = AppColors.Background,
            title = { Text("Go to month", style = AppText.Headline, color = AppColors.Ink) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    months.forEach { month ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Button) {
                                    showMonths = false
                                    val index = days.indexOfFirst { it.monthLabel == month }.coerceAtLeast(0)
                                    scope.launch { listState.animateScrollToItem(index) }
                                },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = month,
                                style = AppText.BodyLarge,
                                fontWeight = if (month == monthLabel) FontWeight.Bold else FontWeight.Normal,
                                color = AppColors.Ink
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMonths = false }) {
                    Text("Close", style = AppText.Button, color = AppColors.Ink)
                }
            }
        )
    }
}

// Selected day: a filled dark circle. A small dot sits under days that have worn items.
@Composable
private fun DayColumn(day: WornDay, onClick: () -> Unit) {
    val spoken = buildString {
        append("${day.weekday} ${day.dayNumber} ${day.monthLabel}")
        if (day.isToday) append(", today")
        append(if (day.worn) ", worn" else ", nothing logged")
    }
    Column(
        modifier = Modifier
            .width(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = spoken
                this.selected = day.isSelected
            }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = day.weekday,
            style = AppText.Caption,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
            color = if (day.isToday) AppColors.Ink else AppColors.Muted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .then(
                    when {
                        day.isSelected -> Modifier.background(AppColors.Primary)
                        day.isToday -> Modifier.border(1.dp, AppColors.Ink, CircleShape)
                        else -> Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${day.dayNumber}",
                style = AppText.BodyLarge,
                fontWeight = if (day.isToday || day.isSelected) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    day.isSelected -> Color.White
                    day.isFuture -> AppColors.Muted
                    else -> AppColors.Ink
                },
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(if (day.worn) AppColors.Ink else Color.Transparent)
        )
    }
}

@Composable
private fun DayDetailPanel(
    detail: WornDetail,
    onItemClick: (String) -> Unit,
    onRemove: () -> Unit,
    onAdd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Surface)
            .padding(20.dp)
    ) {
        // The heading follows the chosen day: Today, Yesterday, Sat 12 Dec
        Text(
            text = detail.title,
            style = AppText.Title,
            color = AppColors.Ink,
            modifier = Modifier.semantics { heading() }
        )

        if (detail.items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(detail.items, key = { it.id }) { item ->
                    Column(
                        modifier = Modifier
                            .width(92.dp)
                            .clickable(role = Role.Button) { onItemClick(item.id) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .background(item.tileColor()),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = rememberImageModel(item.imageUri),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.name,
                            style = AppText.Body,
                            color = AppColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (detail.message.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = detail.message, style = AppText.Body, color = AppColors.Muted)
        }

        if (detail.canRemove) {
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(onClick = onRemove) {
                Text("Unwear this day", style = AppText.Button, color = AppColors.Danger)
            }
        }
        if (detail.canLog) {
            Spacer(modifier = Modifier.height(16.dp))
            FlatButton(text = "Add what you wore", onClick = onAdd)
        }
    }
}

// One line in "Recent wear": little pictures and the day
@Composable
private fun RecentRow(entry: RecentWear, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                entry.items.take(3).forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(item.tileColor()),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = rememberImageModel(item.imageUri),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.title, style = AppText.BodyStrong, color = AppColors.Ink, maxLines = 1)
                Text(
                    text = entry.items.joinToString(", ") { it.name },
                    style = AppText.Caption,
                    color = AppColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(ThinIcons.ChevronRight, contentDescription = null, tint = AppColors.Muted)
        }
        HorizontalDivider(color = AppColors.Divider, modifier = Modifier.padding(horizontal = 20.dp))
    }
}

@Composable
private fun MostWornTile(item: ClothingItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(132.dp)
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(132.dp)
                .height(160.dp)
                .background(item.tileColor()),
            contentAlignment = Alignment.Center
        ) {
            if (!item.imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = rememberImageModel(item.imageUri),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = item.name, style = AppText.BodyStrong, color = AppColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(text = item.wornLabel(), style = AppText.Caption, color = AppColors.Muted, maxLines = 1)
    }
}

// Tick the pieces you wore on a day, up to 12
@Composable
private fun PickerSheet(
    title: String,
    items: List<ClothingItem>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var selected by remember { mutableStateOf(setOf<String>()) }

    AppSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Text(text = "What did you wear?", style = AppText.Headline, color = AppColors.Ink)
            Text(text = title, style = AppText.Body, color = AppColors.Muted)
            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isOn = item.id in selected
                    Column(
                        modifier = Modifier.toggleable(
                            value = isOn,
                            role = Role.Checkbox,
                            onValueChange = {
                                selected = when {
                                    isOn -> selected - item.id
                                    selected.size < 12 -> selected + item.id
                                    else -> selected
                                }
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .background(item.tileColor())
                                .then(
                                    if (isOn) Modifier.border(2.dp, AppColors.Ink) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = rememberImageModel(item.imageUri),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            )
                            if (isOn) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.Primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        ThinIcons.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = item.name, style = AppText.Caption, color = AppColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            FlatButton(
                text = when (selected.size) {
                    0 -> "Choose pieces"
                    1 -> "Save 1 piece"
                    else -> "Save ${selected.size} pieces"
                },
                enabled = selected.isNotEmpty(),
                onClick = { onSave(selected.toList()) }
            )
        }
    }
}