package com.vishalsharma.whatwewear.presentation.worn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts

@Composable
fun WornScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = "Worn",
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            color = AppColors.Ink
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "What you have worn will appear here.",
            fontFamily = AppFonts.Sans,
            fontSize = 17.sp,
            color = AppColors.Muted
        )
    }
}