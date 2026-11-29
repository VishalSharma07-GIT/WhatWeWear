package com.vishalsharma.whatwewear.presentation.wardrobe.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts

@Composable
fun EmptyWardrobeState(onAddClothingClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Your wardrobe is empty",
            fontFamily = AppFonts.Sans,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = AppColors.Ink
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add a photo of a piece to get started.",
            fontFamily = AppFonts.Sans,
            fontSize = 16.sp,
            color = AppColors.Muted
        )
        Spacer(modifier = Modifier.height(24.dp))
        FlatButton(text = "Add an item", onClick = onAddClothingClick)
    }
}