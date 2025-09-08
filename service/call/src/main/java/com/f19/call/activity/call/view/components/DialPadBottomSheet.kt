package com.f19.call.activity.call.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.constants.DeviceUtils.screenWidth
import com.f19.resource.R
import sfPro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialPadBottomSheet(
    current: String,
    onKeyPress: (String) -> Unit,
    onDelete: () -> Unit,
    onEndCall: () -> Unit,
    onTextChange: ((String) -> Unit)? = null,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    LaunchedEffect(Unit) {
        sheetState.expand()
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
        "*" to " ",
        "0" to "+",
        "#" to " "
    )

    var tfv by remember { mutableStateOf(TextFieldValue(current)) }

    var editRef by remember { mutableStateOf<NoImeEditText?>(null) }

    fun readSelectionFromView(): TextRange {
        val et = editRef
        return if (et != null) {
            TextRange(
                et.selectionStart.coerceIn(0, tfv.text.length),
                et.selectionEnd.coerceIn(0, tfv.text.length)
            )
        } else tfv.selection
    }

    val handleDelete = {
        if (tfv.text.isNotEmpty()) {
            if (onTextChange != null) {
                val sel = readSelectionFromView()
                tfv = backspaceAtCursor(tfv.copy(selection = sel)) // chỉ set state
                onTextChange.invoke(tfv.text)
            } else onDelete()
        }
    }

    val handleKeyPress = { key: String ->
        if (onTextChange != null) {
            val sel = readSelectionFromView()
            tfv = insertAtCursor(
                tfv.copy(selection = sel),
                key
            ) // chỉ set state
            onTextChange.invoke(tfv.text)
            onKeyPress(key)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        contentColor = Color.White,
        sheetState = sheetState,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth().wrapContentHeight() ,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.width(screenWidth()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.size(20.dp))
                    DialerEditTextNoIme(
                        state = tfv,
                        onStateChange = { tfv = it; onTextChange?.invoke(it.text) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        onViewReady = { et -> editRef = et }
                    )
                    // Bên phải: Delete
                    if (tfv.text.isNotEmpty()) {
//                        Spacer(modifier = Modifier.size(20.dp))
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delete_dial_pad),
                            contentDescription = "Xóa số",
                            modifier = Modifier
//                                .padding(horizontal = 20.dp)
                                .clickable {
                                    handleDelete()
                                }
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onLongPress = {
                                            onClear()
                                        }
                                    )
                                }
                                .size(20.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.size(20.dp))
                    } else {
                        Spacer(modifier = Modifier.size(20.dp))
                    }
                }
                HorizontalDivider(
                    color = Color(0xfff4f4f4)
                )
                Spacer(Modifier.height(8.dp))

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
                                .clickable { handleKeyPress(digit) },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = digit,
                                    style = if (digit == "*" || digit == "#") {
                                        TextStyle(
                                            fontSize = 34.sp,
                                            fontFamily = sfPro,
                                            fontWeight = FontWeight(400),
                                            color = Color(0x66000000),


                                            textAlign = TextAlign.Center,
                                        )
                                    } else {
                                        TextStyle(
                                            fontSize = 34.sp,
                                            fontFamily = sfPro,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF000000),
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                )
                                if (letters.isNotEmpty()) {
                                    Text(
                                        text = letters,
                                        style = TextStyle(
                                            fontSize = 9.35.sp,
                                            fontFamily = sfPro,
                                            fontWeight = FontWeight(590),
                                            color = Color(0x66000000),

                                            textAlign = TextAlign.Center,
                                            letterSpacing = 0.06.sp,
                                        )
                                    )
                                } else if (digit == "1") {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_for_1),
                                        contentDescription = null,
                                        tint = Color(0x66000000)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(
                    color = Color(0xfff4f4f4)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(modifier = Modifier.size(20.dp))
                    // Button End Call
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .width(70.dp)
                            .background(Color(0xFFE23744), shape = RoundedCornerShape(28.dp))
                            .clickable(onClick = onEndCall),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_call_cancel),
                            contentDescription = "End Call",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // Button Trở lại cuộc gọi
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .width(150.dp)
                            .background(Color(0xFF4CAF50), shape = RoundedCornerShape(28.dp))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Trở lại cuộc gọi",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.White,
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight(500)
                            )
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}