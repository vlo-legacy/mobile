package com.f19.designsystem.components.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton as M3OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun OutlinedCommonButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String,
    borderColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    contentStyle: TextStyle,
    enabled: Boolean = true,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp),
    height: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    buttonColor: Color = MaterialTheme.colorScheme.primary,
) {
    // Tính toán màu sắc dựa trên trạng thái enabled
    val finalBorderColor = if (enabled) {
        borderColor
    } else {
        Color.Transparent
    }
    
    val finalContentColor = if (enabled) {
        contentColor
    } else {
        contentColor.copy(alpha = 0.6f)
    }
    
    val finalButtonColor = if (enabled) {
        buttonColor
    } else {
        buttonColor.copy(alpha = 0.1f)
    }
    
    M3OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(height).widthIn(min = 64.dp),
        enabled = enabled,
        shape = shape,
        border = BorderStroke(1.dp, finalBorderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = finalButtonColor,
            contentColor = finalContentColor,
            disabledContainerColor = finalButtonColor,
            disabledContentColor = finalContentColor,
        ),
        contentPadding = contentPadding
    ) {
        Text(text = text, style = contentStyle)
    }
}