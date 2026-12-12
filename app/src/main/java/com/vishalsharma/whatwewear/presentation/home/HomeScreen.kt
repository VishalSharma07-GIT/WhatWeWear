package com.vishalsharma.whatwewear.presentation.home

import android.Manifest
import android.annotation.SuppressLint
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppText
import com.vishalsharma.whatwewear.utils.rememberImageModel
import com.vishalsharma.whatwewear.utils.tileColor
import com.vishalsharma.whatwewear.utils.typeAndColor
import kotlinx.coroutines.awaitCancellation

// The dashed line round the "Add item" tile
private val DashedOutline = Color(0xFFA7A398)

@Composable
fun HomeScreen(
    onAddClothingClick: () -> Unit,
    onTakePhoto: () -> Unit,
    onPhotosPicked: (List<Uri>) -> Unit,
    onWardrobeClick: () -> Unit,
    onClothingClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    var confirmUnmark by remember { mutableStateOf(false) }

    fun saveResult(ok: Boolean) {
        if (!ok) {
            Toast.makeText(
                context,
                "Couldn't save. Check your connection and try again.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris -> if (uris.isNotEmpty()) onPhotosPicked(uris) }

    // Weather needs the approximate location. We ask once, and the app works without it.
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.refreshWeather() }

    LaunchedEffect(Unit) {
        if (viewModel.hasLocationPermission()) {
            viewModel.refreshWeather()
        } else if (!viewModel.askedForLocation()) {
            viewModel.markAskedForLocation()
            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    // Refresh the date and weather whenever the app comes back
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.onResume()
            awaitCancellation()
        }
    }
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .then(
                // The empty screen fits on one page. The others scroll.
                if (state.mode == HomeMode.Empty) Modifier
                else Modifier.verticalScroll(scrollState)
            )
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = state.greeting,
            style = AppText.Display,
            color = AppColors.Ink,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .semantics { heading() }
        )
        Text(
            text = state.dateLine,
            style = AppText.Body,
            color = AppColors.Muted,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            state.loadFailed -> Text(
                text = "Couldn't load your wardrobe right now.",
                style = AppText.Body,
                color = AppColors.Muted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
            )

            state.mode == HomeMode.Loading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = AppColors.Ink) }

            state.mode == HomeMode.Empty -> EmptyContent(
                modifier = Modifier.weight(1f),
                onTakePhoto = onTakePhoto,
                onChooseGallery = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            state.mode == HomeMode.Building -> BuildingContent(
                state = state,
                onAddItem = onAddClothingClick,
                onWardrobeClick = onWardrobeClick,
                onClothingClick = onClothingClick
            )

            else -> ReadyContent(
                state = state,
                onMarkWorn = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.wearThis(::saveResult)
                },
                onUnmarkWorn = { confirmUnmark = true },
                onAnother = viewModel::shuffle,
                onWardrobeClick = onWardrobeClick,
                onClothingClick = onClothingClick
            )
        }

        if (state.mode != HomeMode.Empty) {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (confirmUnmark) {
        AlertDialog(
            onDismissRequest = { confirmUnmark = false },
            containerColor = AppColors.Background,
            title = { Text("Unmark as worn today?", style = AppText.Headline, color = AppColors.Ink) },
            text = {
                Text(
                    "This removes today's outfit and counts one fewer wear for each piece.",
                    style = AppText.Body, color = AppColors.Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmUnmark = false
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.unwearToday(::saveResult)
                }) { Text("Yes, unmark", style = AppText.Button, color = AppColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmUnmark = false }) {
                    Text("Cancel", style = AppText.Button, color = AppColors.Ink)
                }
            }
        )
    }
}

// ---------- Ready: an outfit for today ----------

@Composable
private fun ReadyContent(
    state: HomeUiState,
    onMarkWorn: () -> Unit,
    onUnmarkWorn: () -> Unit,
    onAnother: () -> Unit,
    onWardrobeClick: () -> Unit,
    onClothingClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Today",
            style = AppText.Section,
            color = AppColors.Ink,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = if (state.wornToday) "Worn today" else "Suggested",
            style = AppText.Body,
            color = AppColors.Muted
        )
    }

    OutfitHero(items = state.outfit, onClick = onClothingClick)

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Spacer(modifier = Modifier.height(18.dp))
        Text(text = state.outfitTitle, style = AppText.Title, color = AppColors.Ink)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = state.outfitReason, style = AppText.Body, color = AppColors.Muted)

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (state.wornToday) {
                FlatButton(
                    text = "Unmark as worn",
                    onClick = onUnmarkWorn,
                    outlined = true,
                    modifier = Modifier.weight(2f)
                )
            } else {
                FlatButton(
                    text = "Mark as worn",
                    icon = Icons.Outlined.Check,
                    onClick = onMarkWorn,
                    modifier = Modifier.weight(2f)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            FlatButton(
                text = "Another",
                onClick = onAnother,
                outlined = true,
                enabled = !state.wornToday,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        HorizontalDivider(color = AppColors.Divider)
        Text(
            text = state.statsLine,
            style = AppText.Body,
            color = AppColors.Muted,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        HorizontalDivider(color = AppColors.Divider)
    }

    if (state.notWorn.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        ItemRow(
            title = "Not worn in 30 days",
            items = state.notWorn,
            onHeaderClick = onWardrobeClick,
            onItemClick = onClothingClick
        )
    }

    if (state.recent.isNotEmpty()) {
        Spacer(modifier = Modifier.height(24.dp))
        ItemRow(
            title = "Recently added",
            items = state.recent,
            onHeaderClick = onWardrobeClick,
            onItemClick = onClothingClick
        )
    }
}

// The outfit laid out loosely on one panel: the top, the bottom and the shoes
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun OutfitHero(items: List<ClothingItem>, onClick: (String) -> Unit) {
    val (top, bottom, shoes) = heroSlots(items)
    // Older photos carry their own beige box, so the panel matches it. New cutouts sit on cream.
    val allTransparent = items.all { it.imageUri?.startsWith("data:image/webp") == true }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .background(if (allTransparent) AppColors.HeroPanel else Color(0xFFF2EBE4))
    ) {
        val w = maxWidth
        val h = maxHeight
        HeroSlot(top, Modifier.offset(w * 0.04f, h * 0.04f).size(w * 0.38f, h * 0.54f), onClick)
        HeroSlot(bottom, Modifier.offset(w * 0.568f, h * 0.04f).size(w * 0.25f, h * 0.42f), onClick)
        HeroSlot(shoes, Modifier.offset(w * 0.40f, h * 0.76f).size(w * 0.40f, h * 0.22f), onClick)
    }
}

private fun heroSlots(items: List<ClothingItem>): Triple<ClothingItem?, ClothingItem?, ClothingItem?> {
    val used = mutableSetOf<String>()
    fun take(match: (ClothingItem) -> Boolean): ClothingItem? =
        items.firstOrNull { it.id !in used && match(it) }?.also { used.add(it.id) }

    var top = take {
        it.category.equals("Tops", true) || it.category.equals("Dresses", true) ||
                it.category.equals("Outerwear", true)
    }
    var bottom = take { it.category.equals("Bottoms", true) }
    var shoes = take { it.category.equals("Shoes", true) }

    // Anything left (an accessory, for example) fills an empty spot
    val rest = items.filter { it.id !in used }.toMutableList()
    if (bottom == null) bottom = rest.removeFirstOrNull()
    if (shoes == null) shoes = rest.removeFirstOrNull()
    if (top == null) top = rest.removeFirstOrNull()
    return Triple(top, bottom, shoes)
}

@Composable
private fun HeroSlot(item: ClothingItem?, modifier: Modifier, onClick: (String) -> Unit) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        if (item != null) {
            AsyncImage(
                model = rememberImageModel(item.imageUri),
                contentDescription = item.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(role = Role.Button) { onClick(item.id) }
            )
        }
    }
}

// A title with an arrow, and a row of tiles that scrolls sideways.
// When onAddClick is given, the row ends with a dashed "Add item" tile.
@Composable
private fun ItemRow(
    title: String,
    items: List<ClothingItem>,
    onHeaderClick: () -> Unit,
    onItemClick: (String) -> Unit,
    onAddClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onHeaderClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = AppText.Section,
            color = AppColors.Ink,
            modifier = Modifier.semantics { heading() }
        )
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = AppColors.Ink)
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items, key = { it.id }) { item ->
            ItemTile(item = item, onClick = { onItemClick(item.id) })
        }
        if (onAddClick != null) {
            item(key = "add_item_tile") {
                AddItemTile(onClick = onAddClick)
            }
        }
    }
}

@Composable
private fun ItemTile(item: ClothingItem, onClick: () -> Unit) {
    val width: Dp = 132.dp
    Column(
        modifier = Modifier
            .width(width)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = listOf(item.name, item.typeAndColor())
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
            }
    ) {
        Box(
            modifier = Modifier
                .width(width)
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
        Text(
            text = item.name,
            style = AppText.BodyStrong,
            color = AppColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.typeAndColor(),
            style = AppText.Caption,
            color = AppColors.Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// 132 x 160 tile, dashed outline, a plus and "Add item". Opens the Add an item sheet.
@Composable
private fun AddItemTile(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(132.dp)
            .height(160.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .drawBehind {
                drawRoundRect(
                    color = DashedOutline,
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(8.dp.toPx(), 6.dp.toPx())
                        )
                    )
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = null,
            tint = AppColors.Ink,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Add item", style = AppText.BodyStrong, color = AppColors.Ink)
    }
}

// ---------- Building: not enough pieces yet ----------

@Composable
private fun BuildingContent(
    state: HomeUiState,
    onAddItem: () -> Unit,
    onWardrobeClick: () -> Unit,
    onClothingClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(AppColors.Surface)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            Text(text = state.needsMoreTitle, style = AppText.Title, color = AppColors.Ink)
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${state.progressFilled} of ${state.progressTotal} added"
                    },
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(state.progressTotal) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                if (index < state.progressFilled) AppColors.Ink else AppColors.Border
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    "Top" to state.hasTop,
                    "Bottoms" to state.hasBottom,
                    "Shoes" to state.hasShoes
                ).forEach { (label, done) ->
                    Row(
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = if (done) "$label, added" else "$label, still needed"
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(if (done) AppColors.Ink else Color.Transparent)
                                .border(1.dp, if (done) AppColors.Ink else AppColors.Border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(
                                    Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = AppText.Body,
                            color = if (done) AppColors.Ink else AppColors.Muted
                        )
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        FlatButton(
            text = "Add item",
            icon = Icons.Outlined.PhotoCamera,
            onClick = onAddItem
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    ItemRow(
        title = "Your items",
        items = state.allItems,
        onHeaderClick = onWardrobeClick,
        onItemClick = onClothingClick,
        onAddClick = onAddItem
    )
}

@Composable
private fun EmptyContent(
    modifier: Modifier = Modifier,
    onTakePhoto: () -> Unit,
    onChooseGallery: () -> Unit
) {
    // On a short phone the numbered steps are left out, so the buttons always stay on screen
    val showSteps = LocalConfiguration.current.screenHeightDp >= 760

    Column(modifier = modifier.fillMaxWidth()) {

        // The camera frame takes whatever height is left over
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 72.dp, max = 240.dp)
                .background(AppColors.Surface),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                val length = minOf(26.dp.toPx(), size.height / 3f)
                val stroke = 2.5.dp.toPx()
                val ink = AppColors.Ink
                val right = size.width
                val bottom = size.height

                drawLine(ink, Offset(0f, 0f), Offset(length, 0f), stroke)
                drawLine(ink, Offset(0f, 0f), Offset(0f, length), stroke)
                drawLine(ink, Offset(right, 0f), Offset(right - length, 0f), stroke)
                drawLine(ink, Offset(right, 0f), Offset(right, length), stroke)
                drawLine(ink, Offset(0f, bottom), Offset(length, bottom), stroke)
                drawLine(ink, Offset(0f, bottom), Offset(0f, bottom - length), stroke)
                drawLine(ink, Offset(right, bottom), Offset(right - length, bottom), stroke)
                drawLine(ink, Offset(right, bottom), Offset(right, bottom - length), stroke)
            }
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = null,
                tint = AppColors.Muted,
                modifier = Modifier.size(30.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "Add your first item", style = AppText.Headline, color = AppColors.Ink)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Take a photo of a piece of clothing. We fill in the details.",
                style = AppText.Body,
                color = AppColors.Muted
            )

            Spacer(modifier = Modifier.height(18.dp))
            FlatButton(
                text = "Take a photo",
                icon = Icons.Outlined.PhotoCamera,
                onClick = onTakePhoto
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlatButton(
                text = "Choose from gallery",
                outlined = true,
                onClick = onChooseGallery
            )

            if (showSteps) {
                Spacer(modifier = Modifier.height(18.dp))
                listOf(
                    "Take a photo of a piece",
                    "Check the details we fill in",
                    "Get an outfit idea each day"
                ).forEachIndexed { index, step ->
                    HorizontalDivider(color = AppColors.Divider)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = AppText.Caption,
                            color = AppColors.Muted,
                            modifier = Modifier.width(36.dp)
                        )
                        Text(text = step, style = AppText.BodyLarge, color = AppColors.Ink)
                    }
                }
                HorizontalDivider(color = AppColors.Divider)
            }
        }
    }
}