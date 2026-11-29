package com.vishalsharma.whatwewear.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.utils.Seasons

private val ControlShape = RoundedCornerShape(6.dp)

@Composable
fun DesignLabel(text: String) {
    Text(
        text = text,
        fontFamily = AppFonts.Sans,
        fontSize = 14.sp,
        color = AppColors.Muted
    )
}

// Flat button: filled dark, or outlined
@Composable
fun FlatButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    val container = when {
        outlined -> Color.Transparent
        enabled -> AppColors.Primary
        else -> AppColors.Border
    }
    val content = when {
        outlined -> if (enabled) AppColors.Ink else AppColors.Muted
        enabled -> Color.White
        else -> AppColors.Muted
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(ControlShape)
            .background(container)
            .then(
                if (outlined) Modifier.border(
                    1.dp,
                    if (enabled) AppColors.Ink else AppColors.Border,
                    ControlShape
                ) else Modifier
            )
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = content
                )
                Spacer(modifier = Modifier.width(10.dp))
            } else if (icon != null) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                color = content,
                fontFamily = AppFonts.Sans,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp
            )
        }
    }
}

// A field you tap to choose from a list. It shows a chevron on the right.
@Composable
fun SelectField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Choose",
    dotColor: Color? = null
) {
    Column(modifier) {
        DesignLabel(label)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(ControlShape)
                .background(AppColors.Field)
                .border(1.dp, AppColors.Border, ControlShape)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(1.dp, AppColors.Border, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = value.ifBlank { placeholder },
                color = if (value.isBlank()) AppColors.Muted else AppColors.Ink,
                fontFamily = AppFonts.Sans,
                fontSize = 16.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = AppColors.Muted)
        }
    }
}

@Composable
fun LabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = ""
) {
    Column(modifier) {
        DesignLabel(label)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(ControlShape)
                .background(AppColors.Field)
                .border(1.dp, AppColors.Border, ControlShape)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    color = AppColors.Muted,
                    fontFamily = AppFonts.Sans,
                    fontSize = 16.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = AppFonts.Sans,
                    fontSize = 16.sp,
                    color = AppColors.Ink
                ),
                cursorBrush = SolidColor(AppColors.Ink),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SelectableChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(shape)
            .background(if (selected) AppColors.Ink else Color.Transparent)
            .border(1.dp, if (selected) AppColors.Ink else AppColors.Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else AppColors.Ink,
            fontFamily = AppFonts.Sans,
            fontSize = 15.sp
        )
    }
}

// Season: tap up to four. "Spring" and "Summer" can be on together.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeasonSelector(value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    val selected = Seasons.parse(value)
    Column(modifier.fillMaxWidth()) {
        DesignLabel("Season")
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Seasons.all.forEach { season ->
                val isOn = selected.any { it.equals(season, ignoreCase = true) }
                SelectableChip(text = season, selected = isOn) {
                    val next = if (isOn) {
                        selected.filterNot { it.equals(season, ignoreCase = true) }.toSet()
                    } else {
                        selected + season
                    }
                    onChange(Seasons.join(next))
                }
            }
        }
    }
}

// The bottom sheet frame from your design: small corners and a thin handle
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppColors.Background,
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(32.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFC9C7C0))
            )
        },
        content = content
    )
}