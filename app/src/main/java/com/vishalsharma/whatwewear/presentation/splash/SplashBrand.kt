package com.vishalsharma.whatwewear.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts

@Composable
fun SplashBrand(
    modifier: Modifier = Modifier,
    contentAlpha: Float = 1f
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.Paper),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(top = 40.dp)
                .graphicsLayer { alpha = contentAlpha }
        ) {
            Text(
                text = "WWW",
                fontFamily = AppFonts.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 68.sp,
                letterSpacing = (-1).sp,
                color = AppColors.Wordmark
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                listOf("WHAT", "WE", "WEAR").forEach { word ->
                    Text(
                        text = word,
                        fontFamily = AppFonts.Mono,
                        fontSize = 14.sp,
                        letterSpacing = 2.sp,
                        color = AppColors.SplashTagline
                    )
                }
            }
        }
    }
}