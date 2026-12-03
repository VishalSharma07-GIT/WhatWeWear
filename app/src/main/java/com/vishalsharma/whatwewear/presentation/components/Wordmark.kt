package com.vishalsharma.whatwewear.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts

@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "WWW",
            fontFamily = AppFonts.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 48.sp,
            letterSpacing = (-1).sp,
            color = AppColors.Wordmark
        )
        Text(
            text = "WHAT  WE  WEAR",
            fontFamily = AppFonts.Mono,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = AppColors.SplashTagline
        )
    }
}