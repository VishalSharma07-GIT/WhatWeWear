package com.vishalsharma.whatwewear.presentation.wardrobe.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.vishalsharma.whatwewear.presentation.components.AppSheet
import com.vishalsharma.whatwewear.presentation.components.ClothingOptions
import com.vishalsharma.whatwewear.presentation.components.DesignLabel
import com.vishalsharma.whatwewear.presentation.components.FlatButton
import com.vishalsharma.whatwewear.presentation.components.SelectableChip
import com.vishalsharma.whatwewear.presentation.components.swatchColor
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppText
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
                    style = AppText.Headline,
                    color = AppColors.Ink,
                    modifier = Modifier.semantics { heading() }
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onReset)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Reset", style = AppText.BodyLarge, color = AppColors.Muted)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            DesignLabel("Type")
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WardrobeCategories.forEach { option ->
                    val selected = option.equals(category, ignoreCase = true)
                    SelectableChip(text = option, selected = selected) {
                        onCategory(if (selected) "All" else option)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            DesignLabel("Colour")
            Spacer(modifier = Modifier.height(6.dp))
            // One row. If there are more colours than fit, it slides sideways.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                ClothingOptions.colors.forEach { option ->
                    val selected = option.equals(color, ignoreCase = true)
                    FilterSwatch(name = option, selected = selected) {
                        onColor(if (selected) "" else option)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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

// A 30dp circle with a 48dp tap area. The chosen one gets an ink ring, 2dp away.
@Composable
private fun FilterSwatch(name: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = name
                this.selected = selected
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .border(
                    width = if (selected) 2.dp else 0.dp,
                    color = if (selected) AppColors.Ink else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val circle = Modifier
                .size(30.dp)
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
}

// 44 x 26 switch. Off is the darker border grey so it can be seen clearly.
@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = AppText.BodyLarge, color = AppColors.Ink)
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (checked) AppColors.Primary else AppColors.Border)
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(AppColors.Field)
            )
        }
    }
}