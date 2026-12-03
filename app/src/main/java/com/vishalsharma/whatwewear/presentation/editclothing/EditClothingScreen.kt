package com.vishalsharma.whatwewear.presentation.editclothing

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.NavBackStackEntry
import coil.compose.AsyncImage
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.presentation.add.TypePickerSheet
import com.vishalsharma.whatwewear.presentation.components.AppSheet
import com.vishalsharma.whatwewear.presentation.components.ClothingOptions
import com.vishalsharma.whatwewear.presentation.components.ColorSwatchPicker
import com.vishalsharma.whatwewear.presentation.components.EditPhotoButton
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.presentation.components.ImageEditorDialog
import com.vishalsharma.whatwewear.presentation.components.LabeledTextField
import com.vishalsharma.whatwewear.presentation.components.SeasonSelector
import com.vishalsharma.whatwewear.presentation.components.SelectField
import com.vishalsharma.whatwewear.presentation.components.swatchColor
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.ui.theme.AppText
import com.vishalsharma.whatwewear.utils.ClothingTypes
import com.vishalsharma.whatwewear.utils.ImageCompressor
import com.vishalsharma.whatwewear.utils.rememberImageModel
import com.vishalsharma.whatwewear.utils.tileTint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EditClothingScreen(
    clothingItem: ClothingItem,
    onClothingUpdated: (ClothingItem) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var name by rememberSaveable { mutableStateOf(clothingItem.name) }
    var type by rememberSaveable {
        mutableStateOf(ClothingTypes.canonical(clothingItem.type) ?: clothingItem.type)
    }
    var category by rememberSaveable { mutableStateOf(clothingItem.category) }
    var color by rememberSaveable { mutableStateOf(clothingItem.color) }
    var season by rememberSaveable { mutableStateOf(clothingItem.season) }
    // not rememberSaveable: the saved photo can be a large piece of text
    var imageUri by remember { mutableStateOf(clothingItem.imageUri) }
    var isSaving by remember { mutableStateOf(false) }
    var showTypePicker by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var editSource by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { imageUri = it.toString() } }

    // New photos are transparent and sit on a tint. Older photos carry their own beige box.
    val tile = if (imageUri?.startsWith("data:image/webp") == true) tileTint(color)
    else Color(0xFFF2EBE4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 20.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Outlined.ChevronLeft,
                    contentDescription = "Back",
                    tint = AppColors.Ink
                )
            }
            Text(text = "Edit item", style = AppText.Headline, color = AppColors.Ink)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(tile),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = rememberImageModel(imageUri),
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp)
                )
                EditPhotoButton(
                    onClick = {
                        imageUri?.let { src ->
                            scope.launch {
                                editSource = withContext(Dispatchers.IO) {
                                    runCatching { ImageCompressor.toBitmap(context, src) }.getOrNull()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Choose a new photo",
                style = AppText.BodyLarge,
                fontWeight = FontWeight.Medium,
                color = AppColors.Ink,
                modifier = Modifier
                    .clickable {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .padding(vertical = 6.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LabeledTextField(label = "Name", value = name, onValueChange = { name = it })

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
        }

        HorizontalDivider(color = AppColors.Divider)
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            FlatButton(
                text = "Save changes",
                enabled = category.isNotBlank(),
                loading = isSaving,
                onClick = {
                    isSaving = true
                    onClothingUpdated(
                        clothingItem.copy(
                            name = name.ifBlank { clothingItem.name },
                            type = type,
                            category = category,
                            color = color,
                            season = season,
                            imageUri = imageUri
                        )
                    )
                }
            )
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

    editSource?.let { bitmap ->
        ImageEditorDialog(
            source = bitmap,
            onDismiss = { editSource = null },
            onDone = { edited ->
                editSource = null
                scope.launch {
                    imageUri = withContext(Dispatchers.Default) {
                        ImageCompressor.bitmapToDataUri(edited)
                    }
                }
            }
        )
    }
}