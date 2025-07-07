package com.f19.chat.create_password_mesage.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.create_password_mesage.viewmodel.CreatePasswordMessageViewModel
import kotlinx.coroutines.delay
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.f19.chat.message_lock.event.MessageLockEvent
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import org.xmlpull.v1.sax2.Driver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePasswordMessageScreen(
    navController: NavController,
    viewModel: CreatePasswordMessageViewModel
) {
    val state by viewModel.state.collectAsState()
    var textFieldValue by remember { mutableStateOf("") }
    var showBottomSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState()

    // Request focus to show keyboard automatically
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(100)
        focusRequester.requestFocus()
    }

    // Show bottom sheet when 4 digits are entered
    LaunchedEffect(state.password) {
        if (state.password.length == 4) {
            showBottomSheet = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Tạo mật khẩu mới",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(top = 51.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nhập mật khẩu mới",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333),
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Password status dots
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = if (index < state.password.length) Color(0xFF4CAF50) else Color(0xFFE0E0E0),
                                shape = CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Invisible TextField to trigger numeric keyboard
            TextField(
                value = textFieldValue,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() } && newValue.length <= 4) {
                        textFieldValue = newValue
                        viewModel.onKeyPressed(newValue)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.dp)
                    .focusRequester(focusRequester)
                    .onKeyEvent { event ->
                        if (event.key == Key.Backspace && textFieldValue.isNotEmpty()) {
                            viewModel.onBackspace()
                            textFieldValue = textFieldValue.dropLast(1)
                            true
                        } else {
                            false
                        }
                    },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = TextStyle(color = Color.Transparent),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }

        // Bottom Sheet when 4 digits are entered
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showBottomSheet = false
                    textFieldValue = ""
                    viewModel.resetPassword()
                    navController.popBackStack()
                },
                sheetState = sheetState,
                containerColor = Color.White,
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tick_password),
                        contentDescription = "Delete Inbox",
                        modifier = Modifier
                            .size(width = 72.dp, height = 72.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Tạo mật khẩu thành công",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF333333),

                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Divider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Bạn có muốn sử dụng vân tay để mở khóa \nnhanh hơn không?",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF333333),

                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    GradientButton(
                        text = "Dùng van tay",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                        ),
                        onClick = {
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 24.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    GradientButton(
                        text = "ó lẽ để sau",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                        ),
                        onClick = {
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 24.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp+ DeviceUtils.navigationBarHeight()))
                }
            }
        }
    }
}