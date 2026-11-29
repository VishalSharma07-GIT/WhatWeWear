package com.vishalsharma.whatwewear.utils

import androidx.compose.ui.graphics.Color
import com.vishalsharma.whatwewear.domain.model.ClothingItem
import com.vishalsharma.whatwewear.ui.theme.AppColors

// The tile colour for a piece, taken from the tints in your design
fun tileTint(color: String): Color = when (color.trim().lowercase()) {
    "green" -> AppColors.TileSage
    "blue" -> AppColors.TileNavy
    "brown" -> AppColors.TileTan
    "red" -> AppColors.TileRose
    "white" -> AppColors.TileCream
    "grey", "gray", "black" -> AppColors.TileGrey
    else -> AppColors.Surface
}

// New photos are transparent (WebP) and sit on a tint. Older photos carry a beige box,
// so their tile uses that same beige and the box disappears.
fun ClothingItem.tileColor(): Color =
    if (imageUri?.startsWith("data:image/webp") == true) tileTint(color)
    else Color(0xFFF2EBE4)