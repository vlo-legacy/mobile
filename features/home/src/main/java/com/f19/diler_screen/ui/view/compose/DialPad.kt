package com.f19.diler_screen.ui.view.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import com.f19.resource.R
import fzPoppins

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
    var showCursor by remember { mutableStateOf(true) }
    
    // Cursor blinking animation
    LaunchedEffect(Unit) {
        while (true) {
            delay(530)
            showCursor = !showCursor
        }
    }
    
    Box(
        modifier = modifier
            .pointerInput(text) {
                detectTapGestures { offset ->
                    val layoutResult = textMeasurer.measure(
                        text = AnnotatedString(text),
                        style = textStyle
                    )
                    
                    val position = layoutResult.getOffsetForPosition(offset)
                    val newCursorPosition = position.coerceIn(0, text.length)
                    onCursorPositionChange(newCursorPosition)
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialPad(
    current: String,
    onKeyPress: (String) -> Unit,
    onDelete: () -> Unit,
    onCall: () -> Unit,
    onAddContact: () -> Unit,
    onTextChange: ((String) -> Unit)? = null,
) {
    // Helper function to calculate cursor position in formatted text
    val calculateFormattedCursorPosition = { cleanText: String, cleanCursorPos: Int ->
        if (cleanText.isEmpty() || cleanCursorPos == 0) {
            0
        } else {
            val beforeCursor = cleanText.substring(0, cleanCursorPos.coerceAtMost(cleanText.length))
            val formattedBeforeCursor = beforeCursor.chunked(3).joinToString(" ")
            formattedBeforeCursor.length
        }
    }
    
    // State for managing cursor position and text
    var textValue by remember { mutableStateOf(current) }
    var cursorPosition by remember { mutableIntStateOf(current.length) }
    var pendingCleanCursorPos by remember { mutableIntStateOf(-1) }
    
    // Update text when current changes
    LaunchedEffect(current) {
        if (current != textValue) {
            textValue = current
            
            // If we have a pending cursor position from a recent operation, use it
            if (pendingCleanCursorPos >= 0) {
                val newCleanText = current.replace(" ", "")
                cursorPosition = calculateFormattedCursorPosition(newCleanText, pendingCleanCursorPos)
                pendingCleanCursorPos = -1 // Reset pending position
            } else {
                // Otherwise, try to maintain relative cursor position
                val newCleanText = current.replace(" ", "")
                val oldCleanCursorPos = textValue.replace(" ", "").length.coerceAtMost(newCleanText.length)
                cursorPosition = calculateFormattedCursorPosition(newCleanText, oldCleanCursorPos)
            }
        }
    }
    
    // Function to handle text and cursor updates
    val handleTextChange: (String, Int) -> Unit = { newText: String, newCursorPos: Int ->
        textValue = newText
        cursorPosition = newCursorPos
        // Notify parent about text change if callback is provided
        onTextChange?.invoke(newText)
    }
    
    // Function to handle key press with cursor position
    val handleKeyPress = { key: String ->
        if (onTextChange != null) {
            // If we have onTextChange callback, handle text internally
            val cleanText = textValue.replace(" ", "")
            val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length
            
            // Insert the new digit at the clean cursor position
            val newCleanText = cleanText.substring(0, cleanCursorPos) + key + cleanText.substring(cleanCursorPos)
            
            // Format the new text
            val formattedText = newCleanText.chunked(3).joinToString(" ")
            
            // Calculate new cursor position in formatted text
            val newCleanCursorPos = cleanCursorPos + 1
            val newFormattedCursorPos = calculateFormattedCursorPosition(newCleanText, newCleanCursorPos)
            
            // Update text and cursor
            handleTextChange(formattedText, newFormattedCursorPos)
        } else {
            // Old behavior - let parent handle the text
            val cleanText = textValue.replace(" ", "")
            val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length
            val newCleanCursorPos = cleanCursorPos + 1
            
            pendingCleanCursorPos = newCleanCursorPos
            onKeyPress(key)
        }
    }
    
    // Function to handle delete with cursor position  
    val handleDelete = {
        if (cursorPosition > 0) {
            if (onTextChange != null) {
                // If we have onTextChange callback, handle text internally
                val cleanText = textValue.replace(" ", "")
                val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length
                
                if (cleanCursorPos > 0) {
                    // Remove the character before cursor in clean text
                    val newCleanText = cleanText.substring(0, cleanCursorPos - 1) + cleanText.substring(cleanCursorPos)
                    
                    // Format the new text
                    val formattedText = if (newCleanText.isEmpty()) "" else newCleanText.chunked(3).joinToString(" ")
                    
                    // Calculate new cursor position in formatted text
                    val newCleanCursorPos = cleanCursorPos - 1
                    val newFormattedCursorPos = calculateFormattedCursorPosition(newCleanText, newCleanCursorPos)
                    
                    // Update text and cursor
                    handleTextChange(formattedText, newFormattedCursorPos)
                }
            } else {
                // Old behavior - let parent handle the text
                val cleanText = textValue.replace(" ", "")
                val cleanCursorPos = textValue.substring(0, cursorPosition).replace(" ", "").length
                
                if (cleanCursorPos > 0) {
                    val newCleanCursorPos = cleanCursorPos - 1
                    pendingCleanCursorPos = newCleanCursorPos
                    onDelete()
                }
            }
        }
    }

    val keys = listOf(
        "1" to "",
        "2" to "ABC",
        "3" to "DEF",
        "4" to "GHI",
        "5" to "JKL",
        "6" to "MNO",
        "7" to "PQRS",
        "8" to "TUV",
        "9" to "WXYZ",
        "*" to "",
        "0" to "+",
        "#" to ""
    )
    Box(
        modifier = Modifier.height(500.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_dial_pad),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(13.dp))
            CustomTextFieldWithCursor(
                text = textValue,
                cursorPosition = cursorPosition,
                onTextChange = handleTextChange,
                onCursorPositionChange = { newPos ->
                    cursorPosition = newPos
                },
                modifier = Modifier.padding(horizontal = 16.dp),
                textStyle = TextStyle(
                    fontSize = 34.09.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFFFFFFFF),
                    letterSpacing = 2.05.sp,
                    textAlign = TextAlign.Center
                )
            )
            Spacer(Modifier.height(30.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 35.dp),
                horizontalArrangement = Arrangement.spacedBy(40.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                userScrollEnabled = false
            ) {
                items(keys) { (digit, letters) ->
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .clickable { handleKeyPress(digit) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .aspectRatio(1f)
                                .clip(CircleShape)

                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        color = Color(0xFFBEC0BE),
                                        blendMode = BlendMode.Multiply
                                    )
                                })
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = digit,
                                style = TextStyle(
                                    fontSize = 28.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(500),
                                    color = Color(0xFFFFFFFF),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            if (letters.isNotEmpty()) {
                                Text(
                                    text = letters,
                                    style = TextStyle(
                                        fontSize = 9.35.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(590),
                                        textAlign = TextAlign.Center,
                                        color = Color(0xFFFFFFFF),
                                    )
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 60.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_add_contact),
                    contentDescription = "Add Contact",
                    modifier = Modifier
                        .clickable { onAddContact() }
                        .width(22.dp)
                        .height(20.dp),
                    tint = Color.White
                )
                Image(
                    modifier = Modifier
                        .clickable { onCall() },
                    painter = painterResource(id = R.drawable.ic_call_dial_pad),
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_delete_dial_pad),
                    contentDescription = null,
                    modifier = Modifier
                        .clickable { handleDelete() }
                        .size(width = 30.1.dp, height = 22.dp),
                )
            }
        }
    }
}