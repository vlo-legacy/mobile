package com.f19.phone.ui.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.*
import androidx.compose.material3.Text
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.shape.RoundedCornerShape


@Composable
fun ReadonlyDialerFieldWithFakeCaret(
    value: String,
    modifier: Modifier = Modifier,
    caretWidth: Dp = 2.dp,
    caretColor: Color = Color.Black,
    caretBlinkMs: Int = 700
) {
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    // Blink alpha 0↔1
    val alpha by rememberInfiniteTransition(label = "blink")
        .animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(caretBlinkMs, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "blinkAnim"
        )

    Box(
        modifier = modifier
            .height(56.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF4F4F4))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .drawBehind {
                // chỉ vẽ caret khi có text layout
                val lr = layoutResult ?: return@drawBehind

                // Lấy rect tại vị trí sau ký tự cuối (giống caret ở cuối chuỗi)
                val cursorRect = lr.getCursorRect(value.length)

                // Cộng thêm padding trái hiện tại của Box (đã đặt .padding)
                val x = cursorRect.left
                val top = cursorRect.top
                val bottom = cursorRect.bottom

                // Vẽ vạch caret
                drawRect(
                    color = caretColor.copy(alpha = alpha),
                    topLeft = Offset(x, top),
                    size = Size(caretWidth.toPx(), bottom - top),
                )
            }
    ) {
        BasicTextField(
            value = value,
            onValueChange = {},              // readOnly → bỏ qua thay đổi
            readOnly = true,                 // KHÔNG mở IME
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 20.sp,
                color = Color(0xFF222222)
            ),
            cursorBrush = SolidColor(Color.Transparent), // ẩn caret thật (nếu lỡ hiện)
            onTextLayout = { layoutResult = it },        // Lưu layout để tính vị trí caret
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text("Nhập số…", color = Color.Gray, fontSize = 20.sp)
                }
                inner()
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
