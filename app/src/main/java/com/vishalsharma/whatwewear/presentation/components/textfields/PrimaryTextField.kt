package com.vishalsharma.whatwewear.presentation.components.textfields

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vishalsharma.whatwewear.ui.theme.AppColors
import com.vishalsharma.whatwewear.ui.theme.AppFonts
import com.vishalsharma.whatwewear.ui.theme.AppText

@Composable
fun PrimaryTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    readOnly: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val leading: (@Composable () -> Unit)? = leadingIcon?.let { icon ->
        { Icon(imageVector = icon, contentDescription = null, tint = AppColors.Ink) }
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, fontFamily = AppFonts.Sans) },
        placeholder = {
            Text(text = placeholder, fontFamily = AppFonts.Sans, color = AppColors.Muted)
        },
        leadingIcon = leading,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        readOnly = readOnly,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        singleLine = true,
        keyboardOptions = keyboardOptions,
        textStyle = AppText.BodyLarge.copy(color = AppColors.Ink),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AppColors.Ink,
            unfocusedBorderColor = AppColors.Border,
            focusedLabelColor = AppColors.Ink,
            unfocusedLabelColor = AppColors.Muted,
            cursorColor = AppColors.Ink,
            focusedContainerColor = AppColors.Field,
            unfocusedContainerColor = AppColors.Field
        )
    )
}