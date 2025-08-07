package com.f19.chat.create_password_mesage.view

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
import androidx.navigation.NavController
import com.f19.chat.create_password_mesage.viewmodel.CreatePasswordMessageViewModel
import kotlinx.coroutines.delay
import androidx.fragment.app.FragmentActivity
import com.f19.chat.create_password_mesage.event.CreatePasswordMessageEvent
import com.f19.common.utils.canUseFingerprint
import com.f19.common.utils.showBiometricPrompt
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePasswordMessageScreen(
    navController: NavController,
    viewModel: CreatePasswordMessageViewModel
) {
    val state by viewModel.state.collectAsState()
    var textFieldValue by remember { mutableStateOf("") }
    var showBottomSheet by remember { mutableStateOf(false) }
    var isConfirmStep by remember { mutableStateOf(false) } // Bước xác nhận
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState()

    // Request focus to show keyboard automatically
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(100)
        focusRequester.requestFocus()
    }

    // Chuyển sang bước xác nhận khi tạo xong mật khẩu
    LaunchedEffect(state.isPasswordSet) {
        if (state.isPasswordSet && !isConfirmStep) {
            isConfirmStep = true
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
                        if (isConfirmStep) "Xác nhận mật khẩu" else "Tạo mật khẩu mới",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (isConfirmStep) {
                            isConfirmStep = false
                            textFieldValue = ""
                            viewModel.onEvent(CreatePasswordMessageEvent.ResetPassword)
                        } else {
                            navController.popBackStack()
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
                text = if (isConfirmStep) "Nhập lại mật khẩu để xác nhận" else "Nhập mật khẩu mới",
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
                                color = if (index < (if (isConfirmStep) state.confirmPassword.length else state.password.length)) 
                                    Color(0xFF4CAF50) else Color(0xFFE0E0E0),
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
                    if (isConfirmStep) {
                        viewModel.onEvent(CreatePasswordMessageEvent.OnConfirmKeyPressed(newValue))
                    } else {
                        viewModel.onEvent(CreatePasswordMessageEvent.OnKeyPressed(newValue))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.dp)
                    .focusRequester(focusRequester)
                    .onKeyEvent { event ->
                        if (event.key == Key.Backspace && textFieldValue.isNotEmpty()) {
                            if (isConfirmStep) {
                                viewModel.onEvent(CreatePasswordMessageEvent.OnConfirmBackspace)
                            } else {
                                viewModel.onEvent(CreatePasswordMessageEvent.OnBackspace)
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
                    viewModel.onEvent(CreatePasswordMessageEvent.ResetConfirmPassword)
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
                        text = "Tạo mật khẩu thành công",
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
                                        viewModel.onEvent(CreatePasswordMessageEvent.EnableFingerprint(true))
                                        showBottomSheet = false
                                        textFieldValue = ""
                                        viewModel.onEvent(CreatePasswordMessageEvent.ResetConfirmPassword)
                                        navController.popBackStack()
                                    },
                                    onFailure = { error ->
                                        viewModel.onEvent(CreatePasswordMessageEvent.SetError(error))
                                    }
                                )
                            } else {
                                viewModel.onEvent(CreatePasswordMessageEvent.SetError("Thiết bị không hỗ trợ vân tay hoặc chưa đăng ký vân tay"))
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
                    Spacer(modifier = Modifier.height(20.dp + DeviceUtils.navigationBarHeight()))
                }
            }
        }
    }
}