package com.f19.designsystem.components.otpview
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomOtpView(
    otpLength: Int = 5,
    onOtpComplete: (String) -> Unit,
    onResendCode: () -> Unit,
    countdown: Int, // Thêm countdown vào parameter
    @SuppressLint("ModifierParameter") modifier: Modifier = Modifier,
    boxSize: Dp = 56.dp,
    boxSpacing: Dp = 16.dp,
    cornerRadius: Dp = 12.dp,
    borderColor: Color = Color(0xFFC525FF),
    backgroundColor: Color = Color(0xFF1E1E1E),
    textColor: Color = Color.White,
    borderWidth: Dp = 2.dp
) {
    var otpText by remember { mutableStateOf("") }
    val focusRequesters = List(otpLength) { FocusRequester() }
    BasicTextField(
        value = TextFieldValue(otpText, selection = TextRange(otpText.length)),
        onValueChange = { newValue ->
            if (newValue.text.length <= otpLength) {
                otpText = newValue.text
                if (otpText.length == otpLength) {
                    onOtpComplete(otpText)
                }
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorationBox = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(boxSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(otpLength) { index ->
                    val char = when {
                        index < otpText.length -> otpText[index].toString()
                        else -> ""
                    }

                    val isFocused = index == otpText.length

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(boxSize)
                            .clip(RoundedCornerShape(cornerRadius))
                            .border(
                                width = borderWidth,
                                color = if (isFocused) borderColor else borderColor.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(cornerRadius)
                            )
                            .background(backgroundColor)
                            .focusRequester(focusRequesters[index])
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused && otpText.length < otpLength) {
                                    focusRequesters[otpText.length].requestFocus()
                                }
                            }
                    ) {
                        Text(
                            text = char,
                            color = textColor,
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center,
                        )
                    }

                }
            }
        },
        textStyle = LocalTextStyle.current.copy(
            color = Color.Transparent, // Hide the actual text field
            fontSize = 0.sp
        ),
        cursorBrush = SolidColor(Color.Transparent), // Hide cursor
        modifier = modifier
            .widthIn(min = (boxSize * otpLength + boxSpacing * (otpLength - 1)))
    )

    // Auto focus first box when composed
    LaunchedEffect(Unit) {
        if (otpText.isEmpty()) {
            focusRequesters[0].requestFocus()
        }
    }

    // Countdown text logic
    if (countdown > 0) {
        Text(
            text = "Gửi lại mã sau ${countdown / 60}:${"%02d".format(countdown % 60)}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clickable(enabled = false) { /* Không click được khi đang đếm ngược */ }
                .padding(top = 16.dp)
        )
    } else {
        Text(
            text = "Gửi lại mã",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable(enabled = true) {
                    onResendCode() // Gọi lại chức năng resend khi countdown = 0
                }
                .padding(top = 16.dp)
        )
    }
}
