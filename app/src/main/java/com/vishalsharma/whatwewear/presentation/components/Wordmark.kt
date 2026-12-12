package com.vishalsharma.whatwewear.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts

// scale = 1f is the splash size from the design (96sp). Use a smaller scale anywhere else.
@Composable
fun Wordmark(modifier: Modifier = Modifier, scale: Float = 1f) {
    val size = 96f * scale

    Column(
        modifier = modifier.width(IntrinsicSize.Max),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "WWW",
            style = TextStyle(
                fontFamily = AppFonts.Serif,
                fontWeight = FontWeight.Normal,
                fontSize = size.sp,
                letterSpacing = (-0.09f * size).sp,
                lineHeight = (0.9f * size).sp
            ),
            color = AppColors.Wordmark,
            maxLines = 1,
            softWrap = false
        )
        // Three columns, one under each W
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("WHAT", "WE", "WEAR").forEach { word ->
                Text(
                    text = word,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontFamily = AppFonts.Mono,
                    fontSize = (10f * scale).sp,
                    letterSpacing = (2f * scale).sp,
                    color = AppColors.SplashTagline,
                    maxLines = 1
                )
            }
        }
    }
}