package com.f19.auth.login_screen.log_in_otp_screen.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel.LoginOtpViewModel
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.textfield.InputField
import com.f19.resource.R
import androidx.compose.material3.Icon as Icon1

@Composable
fun LoginOtpScreen(
    onLoginWithOTP: () -> Unit = {},
    onLoginWithPassword: () -> Unit = {},
    viewModel: LoginOtpViewModel = hiltViewModel() // Assuming you are using Hilt for DI
) {
    /// lấy từ ViewModel
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isError by viewModel.isError.collectAsState()
    val focusManager = LocalFocusManager.current // Focus manager
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()


    /// Vẽ giao diện
    Box(modifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) { // Detect tap gesture to unfocus
            detectTapGestures {
                focusManager.clearFocus() // Unfocus khi chạm ra ngoài
            }
        }
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_login),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(233.dp + statusBarHeight))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Chào mừng bạn 👋",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Mời bạn đăng nhập để sử dụng dịch vụ",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.Gray
                        ),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    InputField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        textStyle = TextStyle(fontSize = 12.sp),
                        value = phoneNumber,
                        onValueChange = { viewModel.onPhoneNumberChange(it) },
                        hint = "Nhập số điện thoại",
                        leadingIcon = {
                            Icon1(imageVector = Icons.Default.Phone, contentDescription = "Phone",modifier = Modifier.size(20.dp))
                        },
                        onClearClick = { viewModel.onPhoneNumberChange("") },
                        keyboardType = KeyboardType.Phone,
                        validator = {
                            when {
                                it.isBlank() -> "Không để trống trường thông tin"
                                it.length != 10 -> "Số điện thoại phải gồm 10 chữ số"
                                it.any { char -> !char.isDigit() } -> "Số điện thoại chỉ chứa chữ số"
                                else -> null
                            }
                        },
                        showValidationError = isError && errorMessage != null, // Hiển thị lỗi
                    )


                    Spacer(modifier = Modifier.height(35.dp))
                    GradientButton(
                        text =  "Đăng nhập bằng OTP",
                        gradient = Brush.horizontalGradient(listOf(Color(0xFF8A2BE2), Color(0xFFDA70D6))),
                        onClick = {
                            viewModel.onPhoneFocusLost() // Kiểm tra lỗi khi mất focus
//                            showError = true
                            if (viewModel.errorMessage.value == null) {
                                onLoginWithOTP() // Chỉ gọi khi không có lỗi
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding( vertical = 16.dp)
                            .height(50.dp)
                    )
                    Spacer(modifier = Modifier.height(35.dp))
                    Text("-------- Hoặc đăng nhâp bằng --------", color = Color.Gray)
                    Spacer(modifier = Modifier.height(31.dp))
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(Color(0xFFD9D9D9), shape = CircleShape)
                            .clickable { onLoginWithPassword() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon1(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Mật khẩu",
                            tint = Color(0xFF9B8AFB),
                            modifier = Modifier.size(27.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .height(10.dp) ,
                    )
                    Text(
                        text = "Mật khẩu",
                        color = Color.Gray,
                        modifier = Modifier,
                        style = TextStyle(fontSize = 12.sp)
                    )
                }
            }
        }
    }
}
