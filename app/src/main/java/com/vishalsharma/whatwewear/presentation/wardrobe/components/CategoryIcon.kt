package com.vishalsharma.whatwewear.presentation.wardrobe.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import com.vishalsharma.whatwewear.ui.theme.AppColors

val WardrobeCategories = listOf("Tops", "Bottoms", "Dresses", "Shoes", "Outerwear", "Accessories")

fun categoryTint(category: String): Color = when (category) {
    "Tops" -> AppColors.TileSage
    "Bottoms" -> AppColors.TileNavy
    "Dresses" -> AppColors.TileRose
    "Shoes" -> AppColors.TileTan
    "Outerwear" -> AppColors.TileKhaki
    "Accessories" -> AppColors.TileSky
    else -> AppColors.Surface
}

private fun categoryPath(category: String): String = when (category) {
    "Tops" -> "M8 4 L4 7 L6 10 L8 9 L8 20 L16 20 L16 9 L18 10 L20 7 L16 4 Q12 7 8 4 Z"
    "Bottoms" -> "M7 3 H17 L16 21 H12.5 L12 9 L11.5 21 H8 Z"
    "Dresses" -> "M9 3 L12 6 L15 3 L14.5 10 L18 21 H6 L9.5 10 Z"
    "Shoes" -> "M3 17 V12 L8 11 Q9.5 14 13 14 L20 16 V17 Z M3 19.5 H21"
    "Outerwear" -> "M9 3 L5 5 L3 12 H6 V20 H18 V12 H21 L19 5 L15 3 L12 8 Z M12 8 V20"
    "Accessories" -> "M5 8 H19 L20 20 H4 Z M9 8 V6 Q9 4 12 4 Q15 4 15 6 V8"
    else -> "M4 4 H10 V10 H4 Z M14 4 H20 V10 H14 Z M4 14 H10 V20 H4 Z M14 14 H20 V20 H14 Z"
}

@Composable
fun CategoryIcon(category: String, tint: Color, modifier: Modifier = Modifier) {
    val path = remember(category) { PathParser().parsePathString(categoryPath(category)).toPath() }
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        withTransform({ scale(s, s, Offset.Zero) }) {
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = 1.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}