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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.components.AppSheet
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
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

    var confirmRemove by remember { mutableStateOf<WornDetail?>(null) }
    var pickerFor by remember { mutableStateOf<WornDetail?>(null) }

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
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Worn",
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            color = AppColors.Ink,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Text(
            text = state.statsLine.ifBlank { "Mark outfits as worn to see them here." },
            fontFamily = AppFonts.Sans,
            fontSize = 18.sp,
            color = AppColors.Muted,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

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
                onSelect = viewModel::selectDate,
                onToday = viewModel::selectToday
            )

            state.detail?.let { detail ->
                Spacer(modifier = Modifier.height(20.dp))
                DayDetailPanel(
                    detail = detail,
                    onItemClick = onClothingClick,
                    onRemove = { confirmRemove = detail },
                    onAdd = { pickerFor = detail }
                )
            }

            if (state.mostWorn.isNotEmpty()) {
                Spacer(modifier = Modifier.height(28.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Most worn",
                        fontFamily = AppFonts.Sans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = AppColors.Ink
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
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
            title = { Text("Unwear this day?") },
            text = {
                Text(
                    "This removes the log for ${detail.title.lowercase()} and takes one off " +
                            "the wear count of each piece."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemove = null
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.removeDay(detail.dateKey, ::saveResult)
                }) { Text("Yes, unwear", color = AppColors.Danger, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = null }) {
                    Text("Cancel", color = AppColors.Ink)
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

// Month heading, a "Today" chip, and a strip of days that scrolls sideways
@Composable
private fun CalendarStrip(
    days: List<WornDay>,
    todayIndex: Int,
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = monthLabel,
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = AppColors.Ink
        )
        val shape = RoundedCornerShape(6.dp)
        Text(
            text = "Today",
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = AppColors.Ink,
            modifier = Modifier
                .clip(shape)
                .border(1.dp, AppColors.Border, shape)
                .clickable {
                    onToday()
                    scope.launch { listState.animateScrollToItem((todayIndex - 3).coerceAtLeast(0)) }
                }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(days, key = { it.dateKey }) { day ->
            DayColumn(day = day, onClick = { onSelect(day.dateKey) })
        }
    }
}

@Composable
private fun DayColumn(day: WornDay, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = day.weekday,
            fontFamily = AppFonts.Sans,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp,
            color = if (day.isToday) AppColors.Ink else AppColors.Muted
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .then(
                    if (day.isSelected) Modifier.border(2.dp, AppColors.Ink, CircleShape)
                    else Modifier
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .then(
                        if (day.worn) Modifier.background(AppColors.Primary)
                        else Modifier.border(1.dp, AppColors.Border, CircleShape)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (day.worn) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = "Worn",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "${day.dayNumber}",
                        fontFamily = AppFonts.Sans,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 15.sp,
                        color = if (day.isFuture) AppColors.Muted else AppColors.Ink
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(if (day.isToday) AppColors.Ink else Color.Transparent)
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
        Text(
            text = detail.title,
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = AppColors.Ink
        )

        if (detail.items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(detail.items, key = { it.id }) { item ->
                    Column(
                        modifier = Modifier
                            .width(92.dp)
                            .clickable { onItemClick(item.id) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .background(item.tileColor()),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = rememberImageModel(item.imageUri),
                                contentDescription = item.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.name,
                            fontFamily = AppFonts.Sans,
                            fontSize = 14.sp,
                            color = AppColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = detail.message,
            fontFamily = AppFonts.Sans,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = AppColors.Muted
        )

        if (detail.canRemove) {
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(onClick = onRemove) {
                Text(
                    "Unwear this day",
                    color = AppColors.Danger,
                    fontFamily = AppFonts.Sans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
        if (detail.canLog) {
            Spacer(modifier = Modifier.height(14.dp))
            FlatButton(text = "Add what you wore", outlined = true, onClick = onAdd)
        }
    }
}

@Composable
private fun MostWornTile(item: ClothingItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(132.dp)
            .clickable(onClick = onClick)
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
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = item.name,
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = AppColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.wornLabel(),
            fontFamily = AppFonts.Sans,
            fontSize = 16.sp,
            color = AppColors.Muted,
            maxLines = 1
        )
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
            Text(
                text = "What did you wear?",
                fontFamily = AppFonts.Sans,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = AppColors.Ink
            )
            Text(
                text = title,
                fontFamily = AppFonts.Sans,
                fontSize = 16.sp,
                color = AppColors.Muted
            )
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
                        modifier = Modifier.clickable {
                            selected = when {
                                isOn -> selected - item.id
                                selected.size < 12 -> selected + item.id
                                else -> selected
                            }
                        }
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
                                contentDescription = item.name,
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
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.name,
                            fontFamily = AppFonts.Sans,
                            fontSize = 13.sp,
                            color = AppColors.Ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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