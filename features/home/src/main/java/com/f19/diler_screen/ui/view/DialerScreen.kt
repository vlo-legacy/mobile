package com.f19.diler_screen.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ModalBottomSheetLayout as ModalBottomSheetLayout1
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.resource.R
import fzPoppins
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialerScreen(showKeyBoard: () -> Unit,) {


    val sheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Expanded,
        skipHalfExpanded = false
    )
    val scope = rememberCoroutineScope()

    var phoneNumber by remember { mutableStateOf("") }

    LaunchedEffect(sheetState.currentValue, phoneNumber) {
        if (sheetState.currentValue == ModalBottomSheetValue.Hidden
            && phoneNumber.isEmpty()
        ) {
            showKeyBoard()
        }
    }

    ModalBottomSheetLayout1(
        sheetState = sheetState,
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.Top
            ) {
                DialPad(
                    current = phoneNumber,
                    onKeyPress = { digit ->
                        // append: chỉ thêm ký tự nếu chưa đầy, xóa mọi dấu spacing nếu cần
                        val cleaned = phoneNumber.replace(" ", "")
                        phoneNumber = (cleaned + digit)
                            .chunked(3).joinToString(" ")    // format lại mỗi 3 số 1 space
                    },
                    onDelete = {
                        // xóa ký tự cuối cùng
                        val cleaned = phoneNumber.replace(" ", "")
                        if (cleaned.isNotEmpty()) {
                            phoneNumber = cleaned
                                .dropLast(1)
                                .chunked(3).joinToString(" ")
                        }
                    },
                    onCall = {
                        // TODO: xử lý gọi đi với phoneNumber
                    },
                    onAddContact = {
                        // TODO: xử lý thêm contact
                    },
                    onDismiss = {
                        scope.launch { sheetState.hide() }
                    }
                )
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .background(Color.Black.copy(alpha = 0.4f))
                .pointerInput(Unit) {
                    detectTapGestures { {} }
                }
        ){

            FloatingActionButton(
                onClick = {
                    scope.launch { sheetState.show() }
                },
                shape = CircleShape,
                containerColor = Color(0xff24A85D),
//                modifier = Modifier.size(51.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(51.dp),
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_keyboard),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 26.dp, height = 22.dp)
                )
            }
        }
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
    onDismiss: () -> Unit
){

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
    ){
        Image(
            painter = painterResource(id = R.drawable.bg_dial_pad),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize(),
//                    .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(13.dp))
            Text(
                text = current,
                style = TextStyle(
                    fontSize = 34.09.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFFFFFFFF),
                    letterSpacing = 2.05.sp,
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
                            .clickable { onKeyPress(digit) },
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
                        .clickable{onAddContact()}
                        .width(22.dp)
                        .height(20.dp),
                    tint = Color.White
                )
                Image(
                    modifier = Modifier
                        .clickable{onCall()},
                    painter = painterResource(id = R.drawable.ic_call_dial_pad),
                    contentDescription = null,
                    contentScale = ContentScale.Crop
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_delete_dial_pad),
                    contentDescription = null,
                    modifier = Modifier.clickable{onDelete()}
                        .size(width = 30.1.dp, height = 22.dp),
                )
            }
        }
    }
}