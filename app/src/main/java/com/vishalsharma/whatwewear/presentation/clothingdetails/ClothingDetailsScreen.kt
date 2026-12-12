package com.vishalsharma.whatwewear.presentation.clothingdetails

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppText
import com.vishalsharma.whatwewear.utils.Seasons
import com.vishalsharma.whatwewear.utils.rememberImageModel
import com.vishalsharma.whatwewear.utils.tileColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun ClothingDetailsScreen(
    clothingItem: ClothingItem,
    isWornToday: Boolean,
    onToggleFavorite: () -> Unit,
    onMarkWorn: ((Boolean) -> Unit) -> Unit,
    onUnmarkWorn: ((Boolean) -> Unit) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUnmarkDialog by remember { mutableStateOf(false) }
    var working by remember { mutableStateOf(false) }

    fun finished(ok: Boolean) {
        working = false
        if (!ok) {
            Toast.makeText(
                context,
                "Couldn't save. Check your connection and try again.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Two rows. The type is in the line under the name, so it is not repeated here.
    val detailRows = listOf(
        "Colour" to clothingItem.color,
        "Category" to categoryLabel(clothingItem.category)
    ).filter { it.second.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Top bar: back on the left, heart and more on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronLeft,
                        contentDescription = "Back",
                        tint = AppColors.Ink,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (clothingItem.isFavorite) Icons.Filled.Favorite
                            else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (clothingItem.isFavorite) "Remove from favourites"
                            else "Add to favourites",
                            tint = AppColors.Ink,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Outlined.MoreHoriz,
                                contentDescription = "More",
                                tint = AppColors.Ink,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Delete", style = AppText.BodyLarge, color = AppColors.Danger) },
                                onClick = {
                                    showMenu = false
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // Photo on a tile of the piece's own colour
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .background(clothingItem.tileColor())
            ) {
                AsyncImage(
                    model = rememberImageModel(clothingItem.imageUri),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 40.dp, vertical = 32.dp)
                )
            }

            // Name and subline
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)) {
                Text(
                    modifier = Modifier.semantics { heading() },
                    text = clothingItem.name,
                    style = AppText.Display.copy(lineHeight = 34.sp),
                    color = AppColors.Ink
                )
                val subline = listOf(
                    clothingItem.type.ifBlank { categoryLabel(clothingItem.category) },
                    Seasons.pretty(clothingItem.season)
                ).filter { it.isNotBlank() }.joinToString(" · ")
                if (subline.isNotBlank()) {
                    Text(
                        text = subline,
                        style = AppText.BodyLarge,
                        color = AppColors.Muted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Times worn, last worn, added
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCell(
                    value = clothingItem.wearCount.toString(),
                    label = "Times worn",
                    modifier = Modifier.weight(1f)
                )
                StatDivider()
                StatCell(
                    value = lastWornText(clothingItem.lastWornAt),
                    label = "Last worn",
                    modifier = Modifier.weight(1f),
                    startPadding = 16.dp
                )
                StatDivider()
                StatCell(
                    value = addedText(clothingItem.createdAt),
                    label = "Added",
                    modifier = Modifier.weight(1f),
                    startPadding = 16.dp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = AppColors.Divider)

            detailRows.forEachIndexed { index, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = label, style = AppText.BodyLarge, color = AppColors.Muted)
                    Text(
                        text = value,
                        style = AppText.BodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.Ink
                    )
                }
                if (index < detailRows.lastIndex) {
                    HorizontalDivider(
                        color = AppColors.Divider,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Mark as worn, and Edit
        HorizontalDivider(color = AppColors.Divider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isWornToday) {
                FlatButton(
                    text = "Unmark as worn",
                    onClick = { showUnmarkDialog = true },
                    outlined = true,
                    enabled = !working,
                    modifier = Modifier.weight(1f)
                )
            } else {
                FlatButton(
                    text = "Mark as worn today",
                    icon = Icons.Outlined.Check,
                    loading = working,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        working = true
                        onMarkWorn(::finished)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, AppColors.Ink, RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button, onClick = onEditClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit",
                    tint = AppColors.Ink,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    if (showUnmarkDialog) {
        AlertDialog(
            onDismissRequest = { showUnmarkDialog = false },
            containerColor = AppColors.Background,
            title = { Text("Unmark as worn today?", style = AppText.Headline, color = AppColors.Ink) },
            text = {
                Text(
                    "This takes ${clothingItem.name} out of today's outfit and counts one fewer wear.",
                    style = AppText.Body, color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showUnmarkDialog = false
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    working = true
                    onUnmarkWorn(::finished)
                }) { Text("Yes, unmark", style = AppText.Button, color = AppColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { showUnmarkDialog = false }) {
                    Text("Cancel", style = AppText.Button, color = AppColors.Ink)
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = AppColors.Background,
            title = { Text("Delete '${clothingItem.name}'?", style = AppText.Headline, color = AppColors.Ink) },
            text = {
                Text(
                    "It will be removed from your wardrobe. This can't be undone.",
                    style = AppText.Body, color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteClick()
                }) { Text("Delete item", style = AppText.Button, color = AppColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", style = AppText.Button, color = AppColors.Ink)
                }
            }
        )
    }
}

@Composable
private fun StatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    startPadding: Dp = 0.dp
) {
    Column(modifier = modifier.padding(start = startPadding)) {
        Text(text = value, style = AppText.Stat, color = AppColors.Ink, maxLines = 1)

        Text(text = label, style = AppText.Body, color = AppColors.Muted)
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(56.dp)
            .background(AppColors.Divider)
    )
}

private fun categoryLabel(category: String): String = when (category.lowercase()) {
    "tops" -> "Top"
    "bottoms" -> "Bottom"
    "dresses" -> "Dress"
    "accessories" -> "Accessory"
    else -> category
}

private fun lastWornText(lastWornAt: Long): String {
    if (lastWornAt <= 0L) return "Never"
    val zone = ZoneId.systemDefault()
    val days = ChronoUnit.DAYS.between(
        Instant.ofEpochMilli(lastWornAt).atZone(zone).toLocalDate(),
        LocalDate.now()
    )
    return when {
        days <= 0 -> "Today"
        days == 1L -> "1 day"
        else -> "$days days"
    }
}

private fun addedText(createdAt: Long): String {
    if (createdAt <= 0L) return "-"
    return Instant.ofEpochMilli(createdAt)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
}