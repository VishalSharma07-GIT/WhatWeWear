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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.wardrobe.components.CategoryIcon
import com.vishalsharma.whatwewear.presentation.wardrobe.components.ClothingCard
import com.vishalsharma.whatwewear.presentation.wardrobe.components.EmptyWardrobeState
import com.vishalsharma.whatwewear.presentation.wardrobe.components.WardrobeCategories
import com.vishalsharma.whatwewear.presentation.wardrobe.components.WardrobeFilterSheet
import com.vishalsharma.whatwewear.presentation.wardrobe.components.WardrobeSearchDialog
import com.vishalsharma.whatwewear.presentation.wardrobe.components.categoryTint
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppText
import com.vishalsharma.whatwewear.utils.hasSeason
import com.vishalsharma.whatwewear.utils.isNotWornLately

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

    // The tabs are always the same, even for a category you have nothing in yet
    val activeCategory = if (category == "All" || category in WardrobeCategories) category else "All"

    val now = System.currentTimeMillis()
    val filtered = clothingItems.filter { item ->
        (activeCategory == "All" || item.category.equals(activeCategory, ignoreCase = true)) &&
                (color.isBlank() || item.color.equals(color, ignoreCase = true)) &&
                (season.isBlank() || item.hasSeason(season)) &&
                (!notWorn || item.isNotWornLately(now)) &&
                (!favouritesOnly || item.isFavorite)
    }

    val otherFiltersActive = color.isNotBlank() || season.isNotBlank() || notWorn || favouritesOnly
    val filterActive = activeCategory != "All" || otherFiltersActive

    fun clearFilters() {
        category = "All"; color = ""; season = ""; notWorn = false; favouritesOnly = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Wardrobe",
            style = AppText.Display,
            color = AppColors.Ink,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .semantics { heading() }
        )
        Text(
            text = if (clothingItems.size == 1) "1 item" else "${clothingItems.size} items",
            style = AppText.Body,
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
                    .clickable(role = Role.Button) { showSearch = true }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = AppColors.Ink)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Search your wardrobe", style = AppText.BodyLarge, color = AppColors.Muted)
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
                    .clickable(role = Role.Button) { showFilter = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = if (filterActive) "Filter, filters on" else "Filter",
                    tint = if (filterActive) Color.White else AppColors.Ink
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (clothingItems.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    CategoryTab(
                        label = "All",
                        selected = activeCategory == "All",
                        onClick = { category = "All" }
                    )
                }
                items(WardrobeCategories) { name ->
                    CategoryTab(
                        label = name,
                        selected = activeCategory == name,
                        onClick = { category = name }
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
                Text(text = "Couldn't load your wardrobe.", style = AppText.Body, color = AppColors.Muted)
                TextButton(onClick = onRetry) {
                    Text("Try again", style = AppText.Button, color = AppColors.Ink)
                }
            }

            clothingItems.isEmpty() -> EmptyWardrobeState(onAddClothingClick = onAddClothingClick)

            // A type you have nothing in yet
            filtered.isEmpty() && activeCategory != "All" && !otherFiltersActive -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Nothing in ${activeCategory.lowercase()} yet",
                    style = AppText.Section,
                    color = AppColors.Ink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Add a piece and it will show up here.", style = AppText.Body, color = AppColors.Muted)
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onAddClothingClick) {
                    Text("Add an item", style = AppText.Button, color = AppColors.Ink)
                }
                TextButton(onClick = { category = "All" }) {
                    Text("Show all", style = AppText.Button, color = AppColors.Muted)
                }
            }

            filtered.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "No matches", style = AppText.Section, color = AppColors.Ink)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "No items fit these filters.", style = AppText.Body, color = AppColors.Muted)
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { clearFilters() }) {
                    Text("Clear filters", style = AppText.Button, color = AppColors.Ink)
                }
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
            onReset = { clearFilters() },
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

// A flat icon on the category's own tint, with a line under the chosen one
@Composable
private fun CategoryTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(if (label.length > 9) 74.dp else 62.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(categoryTint(label)),
            contentAlignment = Alignment.Center
        ) {
            CategoryIcon(
                category = label,
                tint = AppColors.Ink,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = AppText.Label,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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