package com.vishalsharma.whatwewear.presentation.components.buttons

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vishalsharma.whatwewear.presentation.components.FlatButton

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) = FlatButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled)