package com.vishalsharma.whatwewear.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.vishalsharma.whatwewear.R

// Inter for the app, Instrument Serif for splash and onboarding, the phone's mono for the small label.
// To change a font later, change only this file.
object AppFonts {
    val Sans: FontFamily = FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        // Anything still asking for Bold gets SemiBold, as in the design
        Font(R.font.inter_semibold, FontWeight.Bold)
    )

    // Instrument Serif has one weight (Regular)
    val Serif: FontFamily = FontFamily(
        Font(R.font.instrument_serif_regular, FontWeight.Normal)
    )

    val Mono: FontFamily = FontFamily.Monospace
}