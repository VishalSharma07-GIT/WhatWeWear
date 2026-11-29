package com.vishalsharma.whatwewear.presentation.add

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.components.AppSheet
import com.vishalsharma.whatwewear.presentation.components.ClothingOptions
import com.vishalsharma.whatwewear.presentation.components.ColorSwatchPicker
import com.vishalsharma.whatwewear.presentation.components.DesignLabel
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.presentation.components.LabeledTextField
import com.vishalsharma.whatwewear.presentation.components.SeasonSelector
import com.vishalsharma.whatwewear.presentation.components.SelectField
import com.vishalsharma.whatwewear.presentation.components.SelectableChip
import com.vishalsharma.whatwewear.presentation.components.swatchColor
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.utils.ClothingTypes
import com.vishalsharma.whatwewear.utils.Seasons
import com.vishalsharma.whatwewear.utils.rememberImageModel
import com.vishalsharma.whatwewear.utils.tileTint

private fun matchOption(value: String, options: List<String>): String =
    options.firstOrNull { it.equals(value.trim(), ignoreCase = true) } ?: ""

@Composable
fun NewItemSheet(
    photo: Uri,
    positionLabel: String?,
    viewModel: AddClothingViewModel,
    onDismiss: () -> Unit,
    onSave: (ClothingItem, (Boolean) -> Unit) -> Unit
) {
    val state by viewModel.state.collectAsState()

    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var season by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }      // hidden. Filled in by the AI.
    var occasion by remember { mutableStateOf("") }   // hidden. Filled in by the AI.
    var isSaving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    var showTypePicker by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }

    val done = state as? AnalyzeState.Done
    val isReading = state is AnalyzeState.Loading
    val shownImage = done?.cleanImage ?: photo.toString()
    val shownModel = rememberImageModel(shownImage)

    LaunchedEffect(photo) { viewModel.analyze(photo) }

    // Fill only what the user has not already typed
    LaunchedEffect(done?.result) {
        done?.result?.let { r ->
            if (name.isBlank()) name = r.name
            if (type.isBlank()) {
                type = ClothingTypes.canonical(r.type) ?: r.type.replaceFirstChar { it.uppercase() }
            }
            if (category.isBlank()) {
                category = matchOption(r.category, ClothingOptions.categories)
                    .ifBlank { ClothingTypes.categoryOf(r.type).orEmpty() }
            }
            if (color.isBlank()) color = matchOption(r.color, ClothingOptions.colors)
            if (season.isBlank()) season = Seasons.join(Seasons.parse(r.season))
            if (brand.isBlank()) brand = r.brand
            if (occasion.isBlank()) occasion = matchOption(r.occasion, ClothingOptions.occasions)
        }
    }

    AppSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "New item",
                        fontFamily = AppFonts.Sans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = AppColors.Ink
                    )
                    if (positionLabel != null) {
                        Text(
                            text = positionLabel,
                            fontFamily = AppFonts.Sans,
                            fontSize = 14.sp,
                            color = AppColors.Muted
                        )
                    }
                }
                when {
                    isReading -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = AppColors.Ink
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Reading your photo",
                            fontFamily = AppFonts.Sans,
                            fontSize = 15.sp,
                            color = AppColors.Ink
                        )
                    }

                    done != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = AppColors.Ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Filled in from photo",
                            fontFamily = AppFonts.Sans,
                            fontSize = 15.sp,
                            color = AppColors.Ink
                        )
                    }

                    state is AnalyzeState.Failed -> Text(
                        text = "Try again",
                        fontFamily = AppFonts.Sans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = AppColors.Ink,
                        modifier = Modifier.clickable { viewModel.analyze(photo) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Photo and name
            Row {
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(120.dp)
                        .background(
                            if (shownImage.startsWith("data:image/webp")) tileTint(color) else AppColors.Surface
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = shownModel,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    LabeledTextField(label = "Name", value = name, onValueChange = { name = it })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (state is AnalyzeState.Failed) {
                            "We couldn't read the photo. Fill in the details."
                        } else {
                            "Tap any field to change it."
                        },
                        fontFamily = AppFonts.Sans,
                        fontSize = 14.sp,
                        color = AppColors.Muted
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SelectField(
                    label = "Type",
                    value = type,
                    onClick = { showTypePicker = true },
                    modifier = Modifier.weight(1f)
                )
                SelectField(
                    label = "Colour",
                    value = color,
                    onClick = { showColorPicker = true },
                    modifier = Modifier.weight(1f),
                    dotColor = if (color.isNotBlank()) swatchColor(color) else null
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            SeasonSelector(value = season) { season = it }

            Spacer(modifier = Modifier.height(24.dp))

            FlatButton(
                text = "Add to wardrobe",
                enabled = category.isNotBlank() && !isReading,
                loading = isSaving,
                onClick = {
                    isSaving = true
                    saveFailed = false
                    onSave(
                        ClothingItem(
                            id = System.currentTimeMillis().toString(),
                            name = name.ifBlank { "New piece" },
                            brand = brand,
                            category = category,
                            imageUri = shownImage,
                            color = color,
                            season = season,
                            occasion = occasion,
                            type = type
                        )
                    ) { success ->
                        if (!success) {
                            isSaving = false
                            saveFailed = true
                        }
                    }
                }
            )

            if (!isReading && category.isBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Choose a type to continue.",
                    fontFamily = AppFonts.Sans,
                    fontSize = 14.sp,
                    color = AppColors.Muted
                )
            }
            if (saveFailed) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Couldn't save. Check your internet and try again.",
                    fontFamily = AppFonts.Sans,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showTypePicker) {
        TypePickerSheet(
            current = type,
            onPick = { picked ->
                type = picked
                ClothingTypes.categoryOf(picked)?.let { category = it }
                showTypePicker = false
            },
            onDismiss = { showTypePicker = false }
        )
    }

    if (showColorPicker) {
        AppSheet(onDismiss = { showColorPicker = false }) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
            ) {
                ColorSwatchPicker("Colour", ClothingOptions.colors, color) {
                    color = it
                    showColorPicker = false
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TypePickerSheet(current: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    AppSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = "Type",
                fontFamily = AppFonts.Sans,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = AppColors.Ink
            )
            Spacer(modifier = Modifier.height(12.dp))
            ClothingTypes.byCategory.forEach { (category, types) ->
                DesignLabel(category)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    types.forEach { option ->
                        SelectableChip(
                            text = option,
                            selected = option.equals(current, ignoreCase = true)
                        ) { onPick(option) }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}