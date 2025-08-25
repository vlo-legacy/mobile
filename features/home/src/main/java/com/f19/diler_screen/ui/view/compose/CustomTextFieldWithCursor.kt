package com.f19.diler_screen.ui.view.compose


import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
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
    val scope = rememberCoroutineScope()

    // Cursor blinking animation
    LaunchedEffect(Unit) {
        while (true) {
            delay(530)
            showCursor = !showCursor
        }
    }

    // Function to scroll to cursor position and center it
    val scrollToCursor = { targetCursorPosition: Int ->
        scope.launch {
            val layoutResult = textMeasurer.measure(
                text = AnnotatedString(text),
                style = textStyle
            )

            val cursorRect = layoutResult.getCursorRect(
                targetCursorPosition.coerceIn(0, text.length)
            )
            val cursorX = cursorRect.left
            
            // Tính toán vị trí cuộn để con trỏ ở giữa màn hình
            val targetScrollX = if (containerWidth > 0) {
                (cursorX - containerWidth / 2).coerceAtLeast(0f)
            } else {
                cursorX.coerceAtLeast(0f)
            }
            
            scrollState.animateScrollTo(targetScrollX.toInt())
        }
    }

    // Auto-scroll to cursor whenever it changes
    LaunchedEffect(cursorPosition, text) {
        scrollToCursor(cursorPosition)
    }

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
                        
                        // Cuộn để hiển thị con trỏ ở giữa
                        scrollToCursor(newCursorPosition)
                    }
                }
            }
            .pointerInput(text) {
                detectDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        // Khi bắt đầu kéo, đặt con trỏ tại vị trí bắt đầu
                        val layoutResult = textMeasurer.measure(
                            text = AnnotatedString(text),
                            style = textStyle
                        )
                        val position = layoutResult.getOffsetForPosition(offset)
                        val newCursorPosition = position.coerceIn(0, text.length)
                        onCursorPositionChange(newCursorPosition)
                        
                        // Cuộn theo vị trí kéo thả để con trỏ luôn hiển thị
                        scrollToCursor(newCursorPosition)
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
                        
                        // Cuộn theo vị trí kéo thả để con trỏ luôn hiển thị
                        scrollToCursor(newCursorPosition)
                    }
                )
            }
            .drawWithContent {
                drawContent()

                if (showCursor && text.isNotEmpty()) {
                    val layoutResult = textMeasurer.measure(
                        text = AnnotatedString(text),
                        style = textStyle
                    )

                    val cursorOffset = if (cursorPosition <= text.length) {
                        layoutResult.getCursorRect(cursorPosition)
                    } else {
                        layoutResult.getCursorRect(text.length)
                    }

                    // Draw cursor
                    drawLine(
                        color = Color.White,
                        start = Offset(cursorOffset.left, cursorOffset.top),
                        end = Offset(cursorOffset.left, cursorOffset.bottom),
                        strokeWidth = 2.dp.toPx()
                    )
                } else if (showCursor && text.isEmpty()) {
                    // Draw cursor at beginning when text is empty
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, 0f),
                        end = Offset(0f, textStyle.fontSize.toPx()),
                        strokeWidth = 2.dp.toPx()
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