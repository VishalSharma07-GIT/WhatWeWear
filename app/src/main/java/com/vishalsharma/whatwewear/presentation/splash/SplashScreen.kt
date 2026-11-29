package com.vishalsharma.whatwewear.presentation.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vishalsharma.whatwewear.data.preferences.OnboardingPreferences

@Composable
fun SplashScreen(
    onNavigationDecided: (
        hasCompletedOnboarding: Boolean,
        isLoggedIn: Boolean
    ) -> Unit
) {

    val viewModel: SplashViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var startAnimation by remember {
        mutableStateOf(false)
    }
    val context = LocalContext.current
    val onboardingPreferences = remember {
        OnboardingPreferences(context)
    }

    val hasCompletedOnboarding by onboardingPreferences
        .hasCompletedOnboarding
        .collectAsState(initial = false)

    LaunchedEffect(uiState.isLoading) {

        startAnimation = true

        if (!uiState.isLoading) {

            onNavigationDecided(
                hasCompletedOnboarding,
                uiState.isLoggedIn
            )

        }

    }

    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "SplashAlpha"
    )

    SplashBrand(contentAlpha = alpha)
}