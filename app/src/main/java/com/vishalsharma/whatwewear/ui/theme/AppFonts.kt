package com.vishalsharma.whatwewear.ui.theme

import androidx.compose.ui.text.font.FontFamily

// Temporary: uses the phone's built-in fonts, so the app builds without any font files.
// When the real fonts are added (Inter, Newsreader, JetBrains Mono), only this file changes.
object AppFonts {
    val Sans: FontFamily = FontFamily.SansSerif
    val Serif: FontFamily = FontFamily.Serif
    val Mono: FontFamily = FontFamily.Monospace
}