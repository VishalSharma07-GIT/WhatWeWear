package com.vishalsharma.whatwewear.presentation.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.components.ClothingOptions
import com.vishalsharma.whatwewear.presentation.wardrobe.components.ClothingCard
import com.vishalsharma.whatwewear.presentation.wardrobe.components.EmptyWardrobeState
import com.vishalsharma.whatwewear.presentation.wardrobe.components.WardrobeFilterSheet
import com.vishalsharma.whatwewear.presentation.wardrobe.components.WardrobeSearchDialog
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.utils.hasSeason
import com.vishalsharma.whatwewear.utils.isNotWornLately
import com.vishalsharma.whatwewear.utils.rememberImageModel
import com.vishalsharma.whatwewear.utils.tileColor

@Composable
fun WardrobeScreen(
    clothingItems: List<ClothingItem>,
    isLoading: Boolean = false,
    loadError: Boolean = false,
    onRetry: () -> Unit = {},
    onAddClothingClick: () -> Unit = {},
    onClothingClick: (String) -> Unit = {}
) {
    var category by rememberSaveable { mutableStateOf("All") }
    var color by rememberSaveable { mutableStateOf("") }
    var season by rememberSaveable { mutableStateOf("") }
    var notWorn by rememberSaveable { mutableStateOf(false) }
    var favouritesOnly by rememberSaveable { mutableStateOf(false) }
    var showFilter by rememberSaveable { mutableStateOf(false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }

    // Tabs: only categories you own, each showing a photo of your newest piece in it
    val tabs = ClothingOptions.categories.filter { name ->
        clothingItems.any { it.category.equals(name, ignoreCase = true) }
    }
    val activeCategory = if (category == "All" || category in tabs) category else "All"

    val now = System.currentTimeMillis()
    val filtered = clothingItems.filter { item ->
        (activeCategory == "All" || item.category.equals(activeCategory, ignoreCase = true)) &&
                (color.isBlank() || item.color.equals(color, ignoreCase = true)) &&
                (season.isBlank() || item.hasSeason(season)) &&
                (!notWorn || item.isNotWornLately(now)) &&
                (!favouritesOnly || item.isFavorite)
    }

    val filterActive = activeCategory != "All" || color.isNotBlank() ||
            season.isNotBlank() || notWorn || favouritesOnly

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Wardrobe",
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            color = AppColors.Ink,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Text(
            text = if (clothingItems.size == 1) "1 item" else "${clothingItems.size} items",
            fontFamily = AppFonts.Sans,
            fontSize = 18.sp,
            color = AppColors.Muted,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(AppColors.Field)
                    .border(1.dp, AppColors.Border, RoundedCornerShape(6.dp))
                    .clickable { showSearch = true }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = AppColors.Ink)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Search your wardrobe",
                    fontFamily = AppFonts.Sans,
                    fontSize = 18.sp,
                    color = AppColors.Muted
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (filterActive) AppColors.Primary else Color.Transparent)
                    .border(
                        1.dp,
                        if (filterActive) AppColors.Primary else AppColors.Border,
                        RoundedCornerShape(6.dp)
                    )
                    .clickable { showFilter = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Filter",
                    tint = if (filterActive) Color.White else AppColors.Ink
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (clothingItems.isNotEmpty()) {
            LazyRow(contentPadding = PaddingValues(horizontal = 14.dp)) {
                item {
                    CategoryTab(
                        label = "All",
                        photo = null,
                        selected = activeCategory == "All",
                        onClick = { category = "All" }
                    )
                }
                items(tabs) { name ->
                    val sample = clothingItems.firstOrNull {
                        it.category.equals(name, ignoreCase = true) && !it.imageUri.isNullOrBlank()
                    }
                    CategoryTab(
                        label = name,
                        photo = sample?.imageUri,
                        selected = activeCategory == name,
                        onClick = { category = name },
                        tile = sample?.tileColor() ?: AppColors.Surface
                    )
                }
            }
            HorizontalDivider(color = AppColors.Divider)
        }

        when {
            isLoading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                contentAlignment = Alignment.TopCenter
            ) { CircularProgressIndicator(color = AppColors.Ink) }

            loadError -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Couldn't load your wardrobe.",
                    fontFamily = AppFonts.Sans,
                    fontSize = 16.sp,
                    color = AppColors.Muted
                )
                TextButton(onClick = onRetry) { Text("Try again", color = AppColors.Ink) }
            }

            clothingItems.isEmpty() -> EmptyWardrobeState(onAddClothingClick = onAddClothingClick)

            filtered.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No items match these filters.",
                    fontFamily = AppFonts.Sans,
                    fontSize = 16.sp,
                    color = AppColors.Muted
                )
                TextButton(onClick = {
                    category = "All"; color = ""; season = ""; notWorn = false; favouritesOnly = false
                }) { Text("Reset filters", color = AppColors.Ink) }
            }

            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
            ) {
                items(items = filtered, key = { it.id }) { item ->
                    ClothingCard(item = item, onClick = { onClothingClick(item.id) })
                }
            }
        }
    }

    if (showFilter) {
        WardrobeFilterSheet(
            category = activeCategory,
            color = color,
            season = season,
            notWorn = notWorn,
            favouritesOnly = favouritesOnly,
            resultCount = filtered.size,
            onCategory = { category = it },
            onColor = { color = it },
            onSeason = { season = it },
            onNotWorn = { notWorn = it },
            onFavourites = { favouritesOnly = it },
            onReset = {
                category = "All"; color = ""; season = ""; notWorn = false; favouritesOnly = false
            },
            onDismiss = { showFilter = false }
        )
    }

    if (showSearch) {
        WardrobeSearchDialog(
            items = clothingItems,
            onDismiss = { showSearch = false },
            onItemClick = { id ->
                showSearch = false
                onClothingClick(id)
            }
        )
    }
}

@Composable
private fun CategoryTab(
    label: String,
    photo: String?,
    selected: Boolean,
    onClick: () -> Unit,
    tile: Color = AppColors.Surface
) {
    Column(
        modifier = Modifier
            .width(76.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(tile),
            contentAlignment = Alignment.Center
        ) {
            if (photo != null) {
                AsyncImage(
                    model = rememberImageModel(photo),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Checkroom,
                    contentDescription = label,
                    tint = AppColors.Ink
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontFamily = AppFonts.Sans,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 15.sp,
            color = if (selected) AppColors.Ink else AppColors.Muted,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) AppColors.Ink else Color.Transparent)
        )
    }
}