package com.vishalsharma.whatwewear.ui.theme

import androidx.compose.material3.Typography

// Material text styles all point at AppText, so sizes are controlled in one file.
val AppTypography = Typography(
    displayLarge = AppText.Display,
    displayMedium = AppText.Display,
    displaySmall = AppText.Display,
    headlineLarge = AppText.Display,
    headlineMedium = AppText.Headline,
    headlineSmall = AppText.Headline,
    titleLarge = AppText.Headline,
    titleMedium = AppText.Section,
    titleSmall = AppText.BodyStrong,
    bodyLarge = AppText.BodyLarge,
    bodyMedium = AppText.Body,
    bodySmall = AppText.Caption,
    labelLarge = AppText.Button,
    labelMedium = AppText.Caption,
    labelSmall = AppText.Label
)