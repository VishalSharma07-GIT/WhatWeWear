package com.vishalsharma.whatwewear.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

// Thin outline icons: 1.7 stroke, round caps, drawn on a 24 x 24 grid
private fun thin(
    name: String,
    path: String,
    width: Float = 1.7f,
    filled: Boolean = false
): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(path).toNodes(),
        fill = if (filled) SolidColor(Color.Black) else null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()

object ThinIcons {
    private const val HEART =
        "M12 20 C5 14.5 3 11.5 3 8.5 A4.5 4.5 0 0 1 12 7 A4.5 4.5 0 0 1 21 8.5 C21 11.5 19 14.5 12 20 Z"

    val Search by lazy {
        thin("Search", "M10.5 4 A6.5 6.5 0 1 1 10.5 17 A6.5 6.5 0 1 1 10.5 4 Z M15.5 15.5 L20 20")
    }
    val Tune by lazy {
        thin(
            "Tune",
            "M4 7 H12 M16 7 H20 M4 17 H8 M12 17 H20 " +
                    "M14 5 A2 2 0 1 1 14 9 A2 2 0 1 1 14 5 Z M10 15 A2 2 0 1 1 10 19 A2 2 0 1 1 10 15 Z"
        )
    }
    val ChevronLeft by lazy { thin("ChevronLeft", "M15 5 L8 12 L15 19") }
    val ChevronRight by lazy { thin("ChevronRight", "M9 5 L16 12 L9 19") }
    val ChevronDown by lazy { thin("ChevronDown", "M6 9 L12 15 L18 9") }
    val Heart by lazy { thin("Heart", HEART) }
    val HeartFilled by lazy { thin("HeartFilled", HEART, filled = true) }
    val More by lazy { thin("More", "M6 12 H6.01 M12 12 H12.01 M18 12 H18.01", width = 3f) }
    val Check by lazy { thin("Check", "M5 12.5 L10 17.5 L19 7") }
    val Edit by lazy { thin("Edit", "M4 20 H8 L19 9 L15 5 L4 16 Z M13 7 L17 11") }
    val Add by lazy { thin("Add", "M12 5 V19 M5 12 H19") }
    val Close by lazy { thin("Close", "M6 6 L18 18 M18 6 L6 18") }
}