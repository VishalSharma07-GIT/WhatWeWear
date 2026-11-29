package com.vishalsharma.whatwewear.presentation.wardrobe.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.presentation.components.AppSheet
import com.vishalsharma.whatwewear.presentation.components.ClothingOptions
import com.vishalsharma.whatwewear.presentation.components.DesignLabel
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.presentation.components.SelectableChip
import com.vishalsharma.whatwewear.presentation.components.swatchColor
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.utils.NOT_WORN_DAYS
import com.vishalsharma.whatwewear.utils.Seasons

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardrobeFilterSheet(
    category: String,
    color: String,
    season: String,
    notWorn: Boolean,
    favouritesOnly: Boolean,
    resultCount: Int,
    onCategory: (String) -> Unit,
    onColor: (String) -> Unit,
    onSeason: (String) -> Unit,
    onNotWorn: (Boolean) -> Unit,
    onFavourites: (Boolean) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    AppSheet(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter",
                    fontFamily = AppFonts.Sans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = AppColors.Ink
                )
                Text(
                    text = "Reset",
                    fontFamily = AppFonts.Sans,
                    fontSize = 17.sp,
                    color = AppColors.Muted,
                    modifier = Modifier
                        .clickable(onClick = onReset)
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            DesignLabel("Type")
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClothingOptions.categories.forEach { option ->
                    val selected = option.equals(category, ignoreCase = true)
                    SelectableChip(text = option, selected = selected) {
                        onCategory(if (selected) "All" else option)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            DesignLabel("Colour")
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClothingOptions.colors.forEach { option ->
                    val selected = option.equals(color, ignoreCase = true)
                    FilterSwatch(name = option, selected = selected) {
                        onColor(if (selected) "" else option)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            DesignLabel("Season")
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Seasons.all.forEach { option ->
                    val selected = option.equals(season, ignoreCase = true)
                    SelectableChip(text = option, selected = selected) {
                        onSeason(if (selected) "" else option)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            SwitchRow("Not worn in $NOT_WORN_DAYS days", notWorn, onNotWorn)
            HorizontalDivider(color = AppColors.Divider)
            SwitchRow("Favourites only", favouritesOnly, onFavourites)

            Spacer(modifier = Modifier.height(16.dp))

            FlatButton(
                text = if (resultCount == 1) "Show 1 item" else "Show $resultCount items",
                onClick = onDismiss
            )
        }
    }
}

@Composable
private fun FilterSwatch(name: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) AppColors.Ink else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        val circle = Modifier
            .size(36.dp)
            .clip(CircleShape)
        if (name.equals("Other", ignoreCase = true)) {
            Box(
                modifier = circle.background(
                    Brush.sweepGradient(
                        listOf(
                            Color(0xFFE57373), Color(0xFFFFD54F), Color(0xFF81C784),
                            Color(0xFF64B5F6), Color(0xFFBA68C8), Color(0xFFE57373)
                        )
                    )
                )
            )
        } else {
            Box(
                modifier = circle
                    .background(swatchColor(name))
                    .border(1.dp, AppColors.Border, CircleShape)
            )
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = AppFonts.Sans,
            fontSize = 18.sp,
            color = AppColors.Ink
        )
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(if (checked) AppColors.Primary else Color(0xFFC9C6BD))
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AppColors.Field)
            )
        }
    }
}