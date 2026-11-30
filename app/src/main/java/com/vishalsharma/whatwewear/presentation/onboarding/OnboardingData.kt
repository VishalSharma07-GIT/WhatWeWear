package com.vishalsharma.whatwewear.presentation.onboarding

import com.vishalsharma.whatwewear.R
import com.vishalsharma.whatwewear.ui.theme.AppColors

// The pictures are dummies for now. To use your own, change the `image` lines below.
val onboardingPages = listOf(

    OnboardingPage(
        image = R.drawable.onboarding11,
        title = "Your wardrobe,\nalways with you.",
        description = "What We Wear keeps every piece you own in one calm place, so getting dressed takes less thought.",
        background = AppColors.OnboardingSage
    ),

    OnboardingPage(
        image = R.drawable.onboarding12,
        title = "Take a photo.\nWe fill the form.",
        description = "Snap a piece of clothing. The app reads the photo and adds the type, colour and season for you.",
        background = AppColors.OnboardingSky
    ),

    OnboardingPage(
        image = R.drawable.onboarding13,
        title = "Build your whole\ndigital wardrobe.",
        description = "Add a piece at a time. Soon every shirt, trouser and shoe you own sits neatly in one list.",
        background = AppColors.OnboardingCream
    ),

    OnboardingPage(
        image = R.drawable.onboarding11,
        title = "Know what to\nwear today.",
        description = "The app suggests an outfit from your own clothes. Mark it as worn, and it remembers.",
        background = AppColors.OnboardingBlush
    )
)