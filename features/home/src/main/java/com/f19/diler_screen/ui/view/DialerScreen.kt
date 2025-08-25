package com.f19.diler_screen.ui.view

import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material.rememberBottomSheetState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.f19.diler_screen.ui.view.compose.DialerContactCard
import com.f19.diler_screen.ui.viewmodel.DialerScreenViewModel
import com.f19.resource.R
import fzPoppins
import androidx.compose.foundation.lazy.grid.items
import androidx.navigation.NavController
import com.f19.common.constants.Destination
import com.f19.call_ui_handle.view.widget.SimSelectionDialog
import com.f19.diler_screen.ui.view.compose.DialPad

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DialerScreen(
    showKeyBoard: () -> Unit,
    showFastCall: () -> Unit,
    viewModel: DialerScreenViewModel = hiltViewModel(),
    navController: NavController,
) {
    val scope = rememberCoroutineScope()

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberBottomSheetState(BottomSheetValue.Expanded)
    )

    var searchPhoneNumber by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(searchPhoneNumber) {
        viewModel.getMatchingContacts(searchPhoneNumber)
    }

    LaunchedEffect(scaffoldState.bottomSheetState.currentValue, searchPhoneNumber) {
        if (scaffoldState.bottomSheetState.currentValue == BottomSheetValue.Collapsed
            && searchPhoneNumber.isEmpty()
        ) {
            showKeyBoard()
            showFastCall()
        }
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 0.dp,
        backgroundColor = Color.Transparent,
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
//                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.Top
            ) {
                DialPad(
                    current = searchPhoneNumber,
                    onKeyPress = { digit ->
                        // Legacy callback - không sử dụng khi có onTextChange
                    },
                    onDelete = {
                        // Legacy callback - không sử dụng khi có onTextChange
                    },
                    onCall = {
                        viewModel.callHandle(searchPhoneNumber)
                    },
                    onAddContact = {

                    },
                    onTextChange = { newText ->
                        searchPhoneNumber = newText
                    }
                )
            }
        }
    ) {
        if (searchPhoneNumber.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .pointerInput(Unit) {
                        detectTapGestures { {} }
                    }
                    .clickable(
//                        indication = null,
//                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        showKeyBoard()
//                        scope.launch {
//                            scaffoldState.bottomSheetState.collapse()
//                        }
                    }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .background(Color.White)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Spacer(modifier = Modifier.size(5.dp))
                    Row(
                        modifier = Modifier.height(42.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = showKeyBoard, modifier = Modifier.size(12.dp)) {
                            Image(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(12.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Gần đây",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),

                                letterSpacing = 0.25.sp,
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "DANH BẠ",
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF606060),

                            )
                    )
                    Spacer(modifier = Modifier.height(17.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(17.dp),
                    ) {
                        items(state.matchingContacts, key = { it.id }) { log ->
                            DialerContactCard(
                                log,
                                query = searchPhoneNumber,
                                onCall = {
                                    viewModel.callHandle(log.phoneNumbers[0].value)
                                },
                                onSelect = {
                                    navController.navigate(Destination.ViewProfile.withArgs(
                                        log.phoneNumbers[0].value,
                                        "false"
                                    ))
                                }
                            )
                        }
                    }
                }
                FloatingActionButton(
                    onClick = {
                        scope.launch { scaffoldState.bottomSheetState.expand() }
                    },
                    shape = CircleShape,
                    backgroundColor = Color(0xff24A85D),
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
        if (state.showSelectSim == true) {
            SimSelectionDialog(
                simAccounts = state.simAccounts,
                phoneNumber = state.phoneCall,
                currentDefaultSim = 0,
                onDismiss = { viewModel.onDialogDismiss() },
                onConfirm = { sim, setDefault ->
                    viewModel.onSimChosen(sim, setDefault, state.phoneCall)
                }
            )
        }
    }
}


//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun DialPad(
//    current: String,
//    onKeyPress: (String) -> Unit,
//    onDelete: () -> Unit,
//    onCall: () -> Unit,
//    onAddContact: () -> Unit,
//) {
//
//    val keys = listOf(
//        "1" to "",
//        "2" to "ABC",
//        "3" to "DEF",
//        "4" to "GHI",
//        "5" to "JKL",
//        "6" to "MNO",
//        "7" to "PQRS",
//        "8" to "TUV",
//        "9" to "WXYZ",
//        "*" to "",
//        "0" to "+",
//        "#" to ""
//    )
//    Box(
//        modifier = Modifier.height(500.dp)
//    ) {
//        Image(
//            painter = painterResource(id = R.drawable.bg_dial_pad),
//            contentDescription = null,
//            modifier = Modifier.matchParentSize(),
//            contentScale = ContentScale.Crop
//        )
//        Column(
//            modifier = Modifier
//                .fillMaxSize(),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Spacer(Modifier.height(13.dp))
//            Text(
//                maxLines = 1,
//                text = current,
//                style = TextStyle(
//                    fontSize = 34.09.sp,
//                    fontFamily = fzPoppins,
//                    fontWeight = FontWeight(500),
//                    color = Color(0xFFFFFFFF),
//                    letterSpacing = 2.05.sp,
//                )
//            )
//            Spacer(Modifier.height(30.dp))
//
//            LazyVerticalGrid(
//                columns = GridCells.Fixed(3),
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 35.dp),
//                horizontalArrangement = Arrangement.spacedBy(40.dp),
//                verticalArrangement = Arrangement.spacedBy(10.dp),
//                userScrollEnabled = false
//            ) {
//                items(keys) { (digit, letters) ->
//                    Box(
//                        modifier = Modifier
//                            .size(70.dp)
//                            .aspectRatio(1f)
//                            .clip(CircleShape)
//                            .clickable { onKeyPress(digit) },
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Box(
//                            modifier = Modifier
//                                .size(70.dp)
//                                .aspectRatio(1f)
//                                .clip(CircleShape)
//
//                                .drawWithContent {
//                                    drawContent()
//                                    drawRect(
//                                        color = Color(0xFFBEC0BE),
//                                        blendMode = BlendMode.Multiply
//                                    )
//                                })
//                        Column(
//                            horizontalAlignment = Alignment.CenterHorizontally,
//                            verticalArrangement = Arrangement.Center,
//                        ) {
//                            Text(
//                                text = digit,
//                                style = TextStyle(
//                                    fontSize = 28.sp,
//                                    fontFamily = fzPoppins,
//                                    fontWeight = FontWeight(500),
//                                    color = Color(0xFFFFFFFF),
//                                    textAlign = TextAlign.Center,
//                                )
//                            )
//                            if (letters.isNotEmpty()) {
//                                Text(
//                                    text = letters,
//                                    style = TextStyle(
//                                        fontSize = 9.35.sp,
//                                        fontFamily = fzPoppins,
//                                        fontWeight = FontWeight(590),
//                                        textAlign = TextAlign.Center,
//                                        color = Color(0xFFFFFFFF),
//                                    )
//                                )
//                            }
//                        }
//                    }
//                }
//            }
//            Spacer(Modifier.height(10.dp))
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 60.dp),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Icon(
//                    painter = painterResource(id = R.drawable.ic_add_contact),
//                    contentDescription = "Add Contact",
//                    modifier = Modifier
//                        .clickable { onAddContact() }
//                        .width(22.dp)
//                        .height(20.dp),
//                    tint = Color.White
//                )
//                Image(
//                    modifier = Modifier
//                        .clickable { onCall() },
//                    painter = painterResource(id = R.drawable.ic_call_dial_pad),
//                    contentDescription = null,
//                    contentScale = ContentScale.Crop
//                )
//                Image(
//                    painter = painterResource(id = R.drawable.ic_delete_dial_pad),
//                    contentDescription = null,
//                    modifier = Modifier
//                        .clickable { onDelete() }
//                        .size(width = 30.1.dp, height = 22.dp),
//                )
//            }
//        }
//    }
//}