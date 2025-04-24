package com.f19.designsystem.components.textfield

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun InputField(
    visualTransformation: VisualTransformation = VisualTransformation.None,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalTextStyle.current,
    textAlign: TextAlign = TextAlign.Start,
    shape: Shape = RoundedCornerShape(12.dp),
    singleLine: Boolean = true,
    hint: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClearClick: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    validator: (String) -> String? = { null },
    showValidationError: Boolean = false
) {
    // Kiểm tra lỗi bằng hàm validate
    val validationError = if (showValidationError) validator(value) else null

    OutlinedTextField(
        visualTransformation = visualTransformation,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        textStyle = textStyle.copy(textAlign = textAlign),
        shape = shape,
        singleLine = singleLine,
        isError = validationError != null, // Hiển thị lỗi nếu có
        placeholder = {
            Text(
                hint,
                style = textStyle.copy(color = Color.Gray)
            )
        },
        leadingIcon = leadingIcon,
        trailingIcon = {
            Row {
                if (onClearClick != null && value.isNotEmpty()) {
                    IconButton(onClick = onClearClick) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear"
                        )
                    }
                }
                if (trailingIcon != null) {
                    IconButton(onClick = { /* Nếu không có action, để rỗng */ }) {
                        trailingIcon()
                    }
                }
            }
        }
        ,
        keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = keyboardType
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (validationError != null) Color.Red else Color(0xFF0BB0F0),
            unfocusedBorderColor = if (validationError != null) Color.Red else Color.Gray,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )

    // Hiển thị thông báo lỗi nếu có
    if (validationError != null) {
        Text(
            text = validationError,
            color = Color.Red,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .fillMaxWidth() // chiếm toàn bộ chiều ngang
                .padding(start = 16.dp, top = 8.dp),
            textAlign = TextAlign.Start // căn trái
        )
    }
}
