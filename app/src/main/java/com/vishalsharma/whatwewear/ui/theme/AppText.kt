package com.vishalsharma.whatwewear.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppText {

    private fun s(size: Int, weight: FontWeight = FontWeight.Normal, line: Int = 0) =
        TextStyle(
            fontFamily = AppFonts.Sans,
            fontSize = size.sp,
            fontWeight = weight,
            lineHeight = if (line > 0) line.sp else TextStyle.Default.lineHeight
        )

    val Display = s(28, FontWeight.Bold)

    val Headline = s(22, FontWeight.Bold)

    val Section = s(17, FontWeight.Bold)

    val Title = s(16, FontWeight.Bold, line = 22)

    val Body = s(14, line = 20)
    val BodyStrong = s(14, FontWeight.Bold)

    val BodyLarge = s(15)

    val Button = s(15, FontWeight.SemiBold)

    val Caption = s(13)

    val Label = s(12, FontWeight.Medium)

    val Stat = s(28, FontWeight.Bold)
    // Onboarding headline (serif)
    val OnboardingTitle = TextStyle(
        fontFamily = AppFonts.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 37.sp,
        letterSpacing = (-0.5).sp
    )

}