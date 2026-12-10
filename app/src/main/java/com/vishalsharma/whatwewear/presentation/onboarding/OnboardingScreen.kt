package com.vishalsharma.whatwewear.presentation.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.vishalsharma.whatwewear.data.preferences.OnboardingPreferences
import com.vishalsharma.whatwewear.presentation.navigation.NavRoutes
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.ui.theme.AppText
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    navController: NavHostController
) {
    val pagerState = rememberPagerState(
        pageCount = { onboardingPages.size }
    )
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val onboardingPreferences = remember { OnboardingPreferences(context) }

    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    fun finish() {
        scope.launch {
            onboardingPreferences.saveOnboardingCompleted()
            navController.navigate(NavRoutes.Login) {
                popUpTo(NavRoutes.Onboarding) {
                    inclusive = true
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Paper)
    ) {
        // Picture and text, swiped together
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            OnboardingPageContent(
                page = onboardingPages[page],
                modifier = Modifier.fillMaxSize()
            )
        }

        // The dots on the left, Skip or Get started on the right. A row of its own, so nothing overlaps.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Paper)
                .navigationBarsPadding()
                .padding(start = 32.dp, end = 24.dp, top = 4.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PageDots(
                count = onboardingPages.size,
                current = pagerState.currentPage
            )

            Text(
                text = if (isLastPage) "Get started" else "Skip",
                style = AppText.BodyLarge,
                fontWeight = FontWeight.Medium,
                color = AppColors.Ink,
                modifier = Modifier
                    .clickable { finish() }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun PageDots(count: Int, current: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { index ->
            val selected = index == current
            val dotWidth by animateDpAsState(
                targetValue = if (selected) 24.dp else 6.dp,
                label = "dotWidth"
            )
            val dotColor by animateColorAsState(
                targetValue = if (selected) AppColors.Wordmark else AppColors.DotInactive,
                label = "dotColor"
            )
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(dotWidth)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}