package com.vishalsharma.whatwewear.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AppText {

    private fun s(
        size: Int,
        weight: FontWeight = FontWeight.Normal,
        line: Int = 0,
        tracking: Float = 0f
    ) = TextStyle(
        fontFamily = AppFonts.Sans,
        fontSize = size.sp,
        fontWeight = weight,
        letterSpacing = tracking.sp,
        lineHeight = if (line > 0) line.sp else TextStyle.Default.lineHeight
    )

    // Screen titles: 26sp, 600, tracking -0.02em (= -0.52sp)
    val Display = s(26, FontWeight.SemiBold, tracking = -0.52f)

    val Headline = s(22, FontWeight.SemiBold, tracking = -0.3f)

    // Section headings: 17sp, 600
    val Section = s(17, FontWeight.SemiBold)

    val Title = s(16, FontWeight.SemiBold, line = 22)

    val Body = s(14, line = 20)

    // Item names: 15sp, 500
    val BodyStrong = s(15, FontWeight.Medium)

    val BodyLarge = s(15)

    // Button labels: 500
    val Button = s(15, FontWeight.Medium)

    // Small details: 13sp, 400
    val Caption = s(13)

    val Label = s(12, FontWeight.Medium)

    val Stat = s(28, FontWeight.SemiBold)

    // Onboarding headline (serif)
    val OnboardingTitle = TextStyle(
        fontFamily = AppFonts.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 37.sp,
        letterSpacing = (-0.5).sp
    )
}