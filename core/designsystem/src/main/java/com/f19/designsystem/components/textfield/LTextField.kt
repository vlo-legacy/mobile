package com.f19.designsystem.components.textfield

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions,
    height: Dp = 48.dp,
    hintStyle: TextStyle = TextStyle(
        fontFamily = fzPoppins,
        fontSize = 16.sp,
        color = Color.Gray
    ),
    textStyle: TextStyle = TextStyle(
        fontFamily = fzPoppins,
        fontSize = 16.sp,
        color = Color.Black
    ),
    enabled: Boolean = true,
    prefixIcon: (@Composable () -> Unit)? = null,
    suffixIcon: (@Composable () -> Unit)? = null,
    onTap: (() -> Unit)? = null,
    maxLines: Int = 1
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(
                color = if (enabled) Color(0xFFF2F3F5) else Color(0xFFF2F3F5), // Gray background when disabled
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = if (isFocused && enabled) Color(0xFF24A85D) else Color(0x0D000000),
                shape = RoundedCornerShape(24.dp)
            )
            .combinedClickable(
                enabled = enabled, // Disable clicks when not enabled
                onClick = {
                    if (enabled) {
                        onTap?.invoke()
                        focusRequester.requestFocus()
                        Log.d("LTextField", "Tapped on text field, value: $value")
                    }
                },
                onLongClick = null,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        prefixIcon?.invoke()
        if (prefixIcon != null) Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = value,
                onValueChange = { newValue ->
                    if (enabled) {
                        onValueChange(newValue)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused && enabled
                        Log.d("LTextField", "Focus changed: ${focusState.isFocused}, enabled: $enabled, value: $value")
                    },
                textStyle = textStyle.copy(
                    color =  textStyle.color,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                ),
                keyboardOptions = keyboardOptions,
                readOnly = !enabled, // Prevent editing when disabled
                enabled = enabled, // Disable input interactions
                singleLine = maxLines == 1,
                maxLines = maxLines,
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = hintStyle.copy(
                                color = if (enabled) hintStyle.color else Color(0xFFA1A1A1),
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),

                            )
                        )
                    }
                    innerTextField()
                }
            )
        }
        suffixIcon?.invoke()
    }
}