package com.vishalsharma.whatwewear.presentation.wardrobe.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppText
import com.vishalsharma.whatwewear.utils.RecentSearches
import com.vishalsharma.whatwewear.utils.Seasons
import com.vishalsharma.whatwewear.utils.rememberImageModel
import com.vishalsharma.whatwewear.utils.tileColor
import com.vishalsharma.whatwewear.utils.typeAndColor
import com.vishalsharma.whatwewear.utils.wornLabel

@Composable
fun WardrobeSearchDialog(
    items: List<ClothingItem>,
    onDismiss: () -> Unit,
    onItemClick: (String) -> Unit
) {
    val context = LocalContext.current
    val recents = remember { RecentSearches(context) }
    var recentList by remember { mutableStateOf(recents.load()) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    fun commit() {
        if (query.isNotBlank()) {
            recents.add(query)
            recentList = recents.load()
        }
    }

    // Every word you type has to appear somewhere in the item. "shirts" also finds "shirt".
    val tokens = query.trim().lowercase().split(" ")
        .filter { it.isNotBlank() }
        .map { if (it.length > 3 && it.endsWith("s")) it.dropLast(1) else it }

    val results = if (tokens.isEmpty()) emptyList() else items.filter { item ->
        (category == "All" || item.category.equals(category, ignoreCase = true)) &&
                run {
                    val haystack = listOf(
                        item.name, item.type, item.brand, item.color,
                        item.category, Seasons.pretty(item.season)
                    ).joinToString(" ").lowercase()
                    tokens.all { haystack.contains(it) }
                }
    }

    val counts = WardrobeCategories
        .map { name -> name to items.count { it.category.equals(name, ignoreCase = true) } }
        .filter { it.second > 0 }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Background)
                .systemBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(AppColors.Field)
                        .border(1.dp, AppColors.Ink, RoundedCornerShape(6.dp))
                        .padding(start = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = AppColors.Ink)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(text = "Search your wardrobe", style = AppText.BodyLarge, color = AppColors.Muted)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = AppText.BodyLarge.copy(color = AppColors.Ink),
                            cursorBrush = SolidColor(AppColors.Ink),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                commit()
                                keyboard?.hide()
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                    if (query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(role = Role.Button) { query = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = AppColors.Ink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(14.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Cancel", style = AppText.BodyLarge, color = AppColors.Ink)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category tabs with counts
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    SearchTab("All", items.size, category == "All") { category = "All" }
                }
                items(counts) { (name, count) ->
                    SearchTab(name, count, category == name) { category = name }
                }
            }
            HorizontalDivider(color = AppColors.Divider)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
            ) {
                if (query.isNotBlank()) {
                    if (results.isEmpty()) {
                        item(key = "none") {
                            Column(modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)) {
                                Text(
                                    text = "No matches for \"${query.trim()}\"",
                                    style = AppText.Section,
                                    color = AppColors.Ink
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (category == "All") "Try a different word."
                                    else "Try a different word, or look in all types.",
                                    style = AppText.Body,
                                    color = AppColors.Muted
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row {
                                    TextButton(onClick = { query = "" }) {
                                        Text("Clear search", style = AppText.Button, color = AppColors.Ink)
                                    }
                                    if (category != "All") {
                                        TextButton(onClick = { category = "All" }) {
                                            Text("All types", style = AppText.Button, color = AppColors.Muted)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "count") {
                            Text(
                                text = if (results.size == 1) "1 result" else "${results.size} results",
                                style = AppText.Body, color = AppColors.Muted,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }
                        items(results, key = { "result_" + it.id }) { item ->
                            ResultRow(
                                item = item,
                                onClick = {
                                    commit()
                                    onItemClick(item.id)
                                }
                            )
                        }
                    }
                }

                if (query.isBlank() && recentList.isEmpty()) {
                    item(key = "hint") {
                        Text(
                            text = "Search by name, type, colour or season.",
                            style = AppText.Body,
                            color = AppColors.Muted,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                if (recentList.isNotEmpty()) {
                    item(key = "recent_title") {
                        Text(
                            text = "Recent searches",
                            style = AppText.Section,
                            color = AppColors.Ink,
                            modifier = Modifier
                                .padding(top = 28.dp, bottom = 4.dp)
                                .semantics { heading() }
                        )
                    }
                    items(recentList, key = { "recent_$it" }) { recent ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable(role = Role.Button) { query = recent },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = recent, style = AppText.BodyLarge, color = AppColors.Ink, modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable(role = Role.Button) {
                                        recents.remove(recent)
                                        recentList = recents.load()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Remove \"$recent\" from recent searches",
                                    tint = AppColors.Muted,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = AppColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchTab(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(modifier = Modifier.weight(1f, fill = false).heightIn(min = 46.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "$label $count",
                style = AppText.BodyLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) AppColors.Ink else AppColors.Muted
            )
        }
        Box(
            modifier = Modifier
                .height(2.dp)
                .fillMaxWidth()
                .background(if (selected) AppColors.Ink else Color.Transparent)
        )
    }
}

@Composable
private fun ResultRow(item: ClothingItem, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(item.tileColor()),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = rememberImageModel(item.imageUri),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.name, style = AppText.BodyStrong, color = AppColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = item.typeAndColor() + " · " + item.wornLabel(), style = AppText.Caption, color = AppColors.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = AppColors.Muted)
        }
        HorizontalDivider(color = AppColors.Divider)
    }
}