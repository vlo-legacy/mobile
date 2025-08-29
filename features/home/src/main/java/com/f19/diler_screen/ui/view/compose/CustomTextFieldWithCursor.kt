package com.f19.diler_screen.ui.view.compose

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Text
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalTextToolbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

@Composable
fun CustomTextFieldWithCursor(
    text: String,
    cursorPosition: Int,
    onTextChange: (String, Int) -> Unit,
    onCursorPositionChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = TextStyle()
) {
    val textMeasurer = rememberTextMeasurer()
    val scrollState = rememberScrollState()
    var showCursor by remember { mutableStateOf(true) }
    var isDragging by remember { mutableStateOf(false) }
    var containerWidth by remember { mutableStateOf(0f) }
    var lastScrollTime by remember { mutableStateOf(0L) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val clipboardManager = LocalClipboardManager.current
    val textToolbar = LocalTextToolbar.current

    // Cursor blinking animation
    LaunchedEffect(Unit) {
        while (true) {
            delay(530)
            showCursor = !showCursor
        }
    }

    // Tối ưu hóa hàm cuộn con trỏ với debouncing và smooth scrolling
    fun scrollToCursor(targetCursorPosition: Int) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastScrollTime < 16) return // Debounce 60fps
        
        lastScrollTime = currentTime
        
        scope.launch {
            val layoutResult = textMeasurer.measure(
                text = AnnotatedString(text),
                style = textStyle
            )

            val cursorRect = layoutResult.getCursorRect(
                targetCursorPosition.coerceIn(0, text.length)
            )
            val cursorX = cursorRect.left
            
            // Tính toán vị trí cuộn tối ưu với padding
            val padding = with(density) { 20.dp.toPx() }
            val targetScrollX = if (containerWidth > 0) {
                val centerX = containerWidth / 2
                val scrollX = cursorX - centerX
                
                // Thêm padding để con trỏ không sát mép
                when {
                    scrollX < padding -> max(0f, cursorX - padding)
                    scrollX > containerWidth - padding -> min(
                        layoutResult.size.width - containerWidth,
                        cursorX - containerWidth + padding
                    )
                    else -> scrollX
                }
            } else {
                cursorX.coerceAtLeast(0f)
            }
            
            // Smooth scrolling với animation
            scrollState.animateScrollTo(
                targetScrollX.toInt(),
                animationSpec = androidx.compose.animation.core.tween(150)
            )
        }
    }

    // Auto-scroll to cursor với debouncing
    LaunchedEffect(cursorPosition, text) {
        delay(50) // Debounce để tránh scroll quá nhiều
        scrollToCursor(cursorPosition)
    }

    // Sử dụng SelectionContainer để hỗ trợ copy/paste
    SelectionContainer {
        Box(
            modifier = modifier
                .onGloballyPositioned { coordinates ->
                    containerWidth = coordinates.size.width.toFloat()
                }
                .horizontalScroll(scrollState)
                .pointerInput(text) {
                    detectTapGestures { offset ->
                        if (!isDragging) {
                            val layoutResult = textMeasurer.measure(
                                text = AnnotatedString(text),
                                style = textStyle
                            )

                            val position = layoutResult.getOffsetForPosition(offset)
                            val newCursorPosition = position.coerceIn(0, text.length)
                            onCursorPositionChange(newCursorPosition)
                            
                            // Cuộn mượt đến vị trí con trỏ
                            scrollToCursor(newCursorPosition)
                        }
                    }
                }
                .pointerInput(text) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val layoutResult = textMeasurer.measure(
                                text = AnnotatedString(text),
                                style = textStyle
                            )
                            val position = layoutResult.getOffsetForPosition(offset)
                            val newCursorPosition = position.coerceIn(0, text.length)
                            onCursorPositionChange(newCursorPosition)
                        },
                        onDragEnd = {
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val offset = change.position
                            
                            val layoutResult = textMeasurer.measure(
                                text = AnnotatedString(text),
                                style = textStyle
                            )
                            
                            val position = layoutResult.getOffsetForPosition(offset)
                            val newCursorPosition = position.coerceIn(0, text.length)
                            onCursorPositionChange(newCursorPosition)
                            
                            // Cuộn mượt theo vị trí kéo thả
                            scrollToCursor(newCursorPosition)
                        }
                    )
                }
                .drawWithContent {
                    drawContent()

                    if (showCursor) {
                        val layoutResult = textMeasurer.measure(
                            text = AnnotatedString(text),
                            style = textStyle
                        )

                        val cursorOffset = if (cursorPosition <= text.length) {
                            layoutResult.getCursorRect(cursorPosition)
                        } else {
                            layoutResult.getCursorRect(text.length)
                        }

                        // Vẽ con trỏ giống hệ thống với hình dạng I-beam
                        drawSystemCursor(
                            cursorOffset = cursorOffset,
                            textStyle = textStyle,
                            density = density
                        )
                    }
                }
        ) {
            Text(
                text = text.ifEmpty { " " }, // Show space when empty to maintain height
                style = textStyle,
                maxLines = 1,
                overflow = TextOverflow.Visible
            )
        }
    }
}

// Hàm vẽ con trỏ giống hệ thống
private fun DrawScope.drawSystemCursor(
    cursorOffset: androidx.compose.ui.geometry.Rect,
    textStyle: TextStyle,
    density: androidx.compose.ui.unit.Density
) {
    val cursorColor = Color(0xFF24A85D)
    val cursorWidth = with(density) { 2.dp.toPx() }
    val cursorHeight = textStyle.fontSize.toPx() * 1.2f
    
    // Vẽ con trỏ I-beam giống hệ thống
    val centerX = cursorOffset.left
    val topY = cursorOffset.top
    val bottomY = cursorOffset.bottom
    
    // Vẽ đường thẳng chính
    drawLine(
        color = cursorColor,
        start = Offset(centerX, topY),
        end = Offset(centerX, bottomY),
        strokeWidth = cursorWidth
    )
    
    // Vẽ các đường ngang nhỏ ở đầu và cuối để tạo hiệu ứng I-beam
    val horizontalLineLength = with(density) { 4.dp.toPx() }
    val horizontalLineWidth = with(density) { 1.dp.toPx() }
    
    // Đường ngang ở đầu
    drawLine(
        color = cursorColor,
        start = Offset(centerX - horizontalLineLength / 2, topY),
        end = Offset(centerX + horizontalLineLength / 2, topY),
        strokeWidth = horizontalLineWidth
    )
    
    // Đường ngang ở cuối
    drawLine(
        color = cursorColor,
        start = Offset(centerX - horizontalLineLength / 2, bottomY),
        end = Offset(centerX + horizontalLineLength / 2, bottomY),
        strokeWidth = horizontalLineWidth
    )
}