package com.f19.auth.components

import androidx.compose.runtime.Composable
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.f19.resource.R

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    icon: Int? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    masked: Boolean = false,
    onVisibilityToggle: (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(hint, color = Color(0xFF888888)) },
        leadingIcon = icon?.let { resId ->
            {
                Icon(
                    painter = painterResource(id = resId),
                    contentDescription = null,
                    tint = Color(0xFF888888)
                )
            }
        },
        trailingIcon = {
            onVisibilityToggle?.let {
                IconButton(onClick = it) {
                    Icon(
                        painterResource(if (masked) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                        contentDescription = null,
                        tint = Color(0xFF888888)
                    )
                }
            }
        },
        visualTransformation = if (masked) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = keyboard),
        colors = TextFieldDefaults.colors(
            // container
            focusedContainerColor      = Color(0xFF2A2A36),
            unfocusedContainerColor    = Color(0xFF2A2A36),
            disabledContainerColor     = Color(0xFF2A2A36),

            // text
            focusedTextColor           = Color.White,
            unfocusedTextColor         = Color.White,
            disabledTextColor          = Color.White,

            // cursor
            cursorColor                = Color(0xFFE040FB),
            errorCursorColor           = Color(0xFFE040FB),

            // indicator
            focusedIndicatorColor      = Color.Transparent,
            unfocusedIndicatorColor    = Color.Transparent,
            disabledIndicatorColor     = Color.Transparent
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}