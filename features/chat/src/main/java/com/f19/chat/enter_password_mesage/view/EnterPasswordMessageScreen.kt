package com.f19.chat.enter_password_mesage.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.session.ConversationSession
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.utils.canUseFingerprint
import com.f19.common.utils.showBiometricPrompt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterPasswordMessageScreen(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    // Lấy mode từ arguments
    val mode = navController.currentBackStackEntry?.arguments?.getString("mode") ?: "unlock"
    val state by viewModel.state.collectAsState()
    var textFieldValue by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf<String?>(null) }
    var hasEnteredFullPasscode by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.isFingerprintEnabled, state.passcode) {
        if (canUseFingerprint(context) && state.isFingerprintEnabled && state.passcode != null) {
            showBiometricPrompt(
                activity = context as FragmentActivity,
                onSuccess = {
                    ConversationSession.setAuthenticated(true)
                    navController.popBackStack()
                },
                onFailure = { error ->
                    // Có thể thêm thông báo lỗi nếu cần
                }
            )
        }
    }

    // Navigate back to ConversationScreen if authenticated
    LaunchedEffect(state.isAuthenticated) {
        if (state.isAuthenticated) {
            if (mode == "change") {
                // Nếu là mode change, chuyển đến màn hình tạo mật khẩu mới
                navController.navigate("create_password_message")
            } else {
                // Nếu là mode unlock, quay về màn hình trước
                ConversationSession.setAuthenticated(true)
                navController.popBackStack()
            }
        }
    }

    // Xử lý kết quả xác thực mật khẩu
    LaunchedEffect(state.isAuthenticated, hasEnteredFullPasscode) {
        if (hasEnteredFullPasscode) {
            // Đợi một chút để đảm bảo state đã được cập nhật
            kotlinx.coroutines.delay(100)
            
            if (state.isAuthenticated) {
                // Mật khẩu đúng - không hiển thị lỗi, chỉ reset textField
                passcodeError = null
                textFieldValue = ""
                hasEnteredFullPasscode = false
            } else {
                // Mật khẩu sai - hiển thị lỗi và reset textField
                passcodeError = "Mật khẩu không đúng"
                textFieldValue = ""
                hasEnteredFullPasscode = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (mode == "change") "Xác nhận mật khẩu cũ" else "Kích hoạt khóa mật khẩu",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp,
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.Close, contentDescription = "Back")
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
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures {
                        focusManager.clearFocus()
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(167.dp))
            Text(
                text = if (mode == "change") "Nhập mật khẩu hiện tại" else "Nhập mật khẩu",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333),
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Password status dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 16.dp) // Increase touch area
                    .pointerInput(Unit) {
                        detectTapGestures {
                            focusRequester.requestFocus()
                        }
                    }
            ) {
                repeat(4) { index ->
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(
                                color = if (index < textFieldValue.length) Color(0xFF4CAF50) else Color.White
                            )
                            .then(
                                if (index < textFieldValue.length) Modifier
                                else Modifier.border(1.dp, Color(0xFF9DAB9D), CircleShape)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Invisible TextField to trigger numeric keyboard
            TextField(
                value = textFieldValue,
                onValueChange = { newValue ->
                    // Xóa lỗi khi bắt đầu nhập lại
                    passcodeError = null
                    // Chỉ xử lý nếu hiện tại chưa đủ 4 ký tự
                    if (textFieldValue.length < 4) {
                        if (newValue.all { it.isDigit() }) {
                            textFieldValue = newValue
                            if (newValue.length == 4) {
                                hasEnteredFullPasscode = true
                                viewModel.onEvent(ConversationEvent.VerifyPasscode(newValue))
                            }
                        } else {
                            passcodeError = "Vui lòng chỉ nhập số"
                        }
                    }
                    // Nếu textFieldValue đã dài 4 ký tự, bỏ qua mọi đầu vào mới
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.dp)
                    .focusRequester(focusRequester)
                    .onKeyEvent { event ->
                        if (event.key == Key.Backspace && textFieldValue.isNotEmpty()) {
                            textFieldValue = textFieldValue.dropLast(1)
                            passcodeError = null // Xóa lỗi khi xóa ký tự
                            hasEnteredFullPasscode = false // Reset flag khi xóa ký tự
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

            // Display error if any
            passcodeError?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = it,
                    color = Color.Red,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}