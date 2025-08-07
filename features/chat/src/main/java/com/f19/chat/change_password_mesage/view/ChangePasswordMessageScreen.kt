package com.f19.chat.change_password_mesage.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.change_password_mesage.event.ChangePasswordMessageEvent
import com.f19.chat.change_password_mesage.viewmodel.ChangePasswordMessageViewModel
import com.f19.common.utils.canUseFingerprint
import com.f19.common.utils.showBiometricPrompt
import com.f19.designsystem.components.button.GradientButton
import com.f19.resource.R
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordMessageScreen(
    navController: NavController,
    viewModel: ChangePasswordMessageViewModel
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

    // Chuyển sang bước nhập mật khẩu mới khi xác thực mật khẩu cũ thành công
    LaunchedEffect(state.isOldPasswordVerified) {
        if (state.isOldPasswordVerified) {
            textFieldValue = ""
            delay(100)
            focusRequester.requestFocus()
        }
    }

    // Chuyển sang bước xác nhận khi nhập xong mật khẩu mới
    LaunchedEffect(state.isNewPasswordSet) {
        if (state.isNewPasswordSet) {
            textFieldValue = ""
            delay(100)
            focusRequester.requestFocus()
        }
    }

    // Hiển thị bottom sheet khi xác nhận thành công
    LaunchedEffect(state.isPasswordConfirmed) {
        if (state.isPasswordConfirmed) {
            showBottomSheet = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            state.isPasswordConfirmed -> "Thay đổi mật khẩu"
                            state.isNewPasswordSet -> "Xác nhận mật khẩu mới"
                            state.isOldPasswordVerified -> "Nhập mật khẩu mới"
                            else -> "Xác thực mật khẩu cũ"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { 
                        when {
                            state.isPasswordConfirmed -> {
                                viewModel.onEvent(ChangePasswordMessageEvent.ResetConfirmPassword)
                            }
                            state.isNewPasswordSet -> {
                                viewModel.onEvent(ChangePasswordMessageEvent.ResetConfirmPassword)
                            }
                            state.isOldPasswordVerified -> {
                                viewModel.onEvent(ChangePasswordMessageEvent.ResetOldPassword)
                            }
                            else -> {
                                navController.popBackStack()
                            }
                        }
                    }) {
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
                text = when {
                    state.isPasswordConfirmed -> "Thay đổi mật khẩu thành công"
                    state.isNewPasswordSet -> "Nhập lại mật khẩu mới để xác nhận"
                    state.isOldPasswordVerified -> "Nhập mật khẩu mới"
                    else -> "Nhập mật khẩu cũ để xác thực"
                },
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
                                color = when {
                                    state.isPasswordConfirmed -> Color(0xFF4CAF50)
                                    state.isNewPasswordSet -> if (index < state.confirmPassword.length) Color(0xFF4CAF50) else Color(0xFFE0E0E0)
                                    state.isOldPasswordVerified -> if (index < state.newPassword.length) Color(0xFF4CAF50) else Color(0xFFE0E0E0)
                                    else -> if (index < state.oldPassword.length) Color(0xFF4CAF50) else Color(0xFFE0E0E0)
                                },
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
                    textFieldValue = newValue
                    when {
                        state.isPasswordConfirmed -> {
                            // Không cần xử lý gì khi đã hoàn thành
                        }
                        state.isNewPasswordSet -> {
                            viewModel.onEvent(ChangePasswordMessageEvent.OnConfirmKeyPressed(newValue))
                        }
                        state.isOldPasswordVerified -> {
                            viewModel.onEvent(ChangePasswordMessageEvent.OnNewPasswordKeyPressed(newValue))
                        }
                        else -> {
                            viewModel.onEvent(ChangePasswordMessageEvent.OnOldPasswordKeyPressed(newValue))
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.dp)
                    .focusRequester(focusRequester)
                    .onKeyEvent { event ->
                        if (event.key == Key.Backspace && textFieldValue.isNotEmpty()) {
                            when {
                                state.isPasswordConfirmed -> {
                                    // Không cần xử lý gì khi đã hoàn thành
                                }
                                state.isNewPasswordSet -> {
                                    viewModel.onEvent(ChangePasswordMessageEvent.OnConfirmBackspace)
                                }
                                state.isOldPasswordVerified -> {
                                    viewModel.onEvent(ChangePasswordMessageEvent.OnNewPasswordBackspace)
                                }
                                else -> {
                                    viewModel.onEvent(ChangePasswordMessageEvent.OnOldPasswordBackspace)
                                }
                            }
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

            // Hiển thị lỗi nếu có
            state.error?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = it,
                    color = Color.Red,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bottom Sheet when password is confirmed
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showBottomSheet = false
                    textFieldValue = ""
                    viewModel.onEvent(ChangePasswordMessageEvent.ResetConfirmPassword)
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
                        contentDescription = "Password Confirmed",
                        modifier = Modifier
                            .size(width = 72.dp, height = 72.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Thay đổi mật khẩu thành công",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF333333),
                            textAlign = TextAlign.Center
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Divider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Bạn có muốn sử dụng vân tay để mở khóa nhanh hơn không?",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF333333),
                            textAlign = TextAlign.Center
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    GradientButton(
                        text = "Dùng vân tay",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                        ),
                        onClick = {
                            if (canUseFingerprint(context)) {
                                showBiometricPrompt(
                                    activity = context as FragmentActivity,
                                    onSuccess = {
                                        viewModel.onEvent(ChangePasswordMessageEvent.EnableFingerprint(true))
                                        showBottomSheet = false
                                        textFieldValue = ""
                                        viewModel.onEvent(ChangePasswordMessageEvent.ResetConfirmPassword)
                                        navController.popBackStack()
                                    },
                                    onFailure = { error ->
                                        viewModel.onEvent(ChangePasswordMessageEvent.SetError(error))
                                    }
                                )
                            } else {
                                viewModel.onEvent(ChangePasswordMessageEvent.SetError("Thiết bị không hỗ trợ vân tay hoặc chưa đăng ký vân tay"))
                            }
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
                        text = "Có lẽ để sau",
                        gradient = Brush.horizontalGradient(
                            listOf(Color(0xFFEFEFEF), Color(0xFFEFEFEF))
                        ),
                        onClick = {
                            showBottomSheet = false
                            textFieldValue = ""
                            navController.popBackStack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF595959)
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
} 