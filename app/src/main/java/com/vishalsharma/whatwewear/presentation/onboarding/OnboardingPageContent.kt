package com.vishalsharma.whatwewear.presentation.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts

@Composable
fun OnboardingPageContent(
    page: OnboardingPage,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {

        // The picture, full width, on the page's own colour
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.64f)
                .background(page.background)
        ) {
            Image(
                painter = painterResource(id = page.image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // The text
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.36f)
                .background(AppColors.Paper)
                .padding(start = 32.dp, end = 32.dp, top = 40.dp)
        ) {
            Text(
                text = page.title,
                fontFamily = AppFonts.Serif,
                fontWeight = FontWeight.Medium,
                fontSize = 40.sp,
                lineHeight = 45.sp,
                letterSpacing = (-0.5).sp,
                color = AppColors.Wordmark
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = page.description,
                fontFamily = AppFonts.Sans,
                fontSize = 16.sp,
                lineHeight = 25.sp,
                color = AppColors.OnboardingBody
            )
        }
    }
}