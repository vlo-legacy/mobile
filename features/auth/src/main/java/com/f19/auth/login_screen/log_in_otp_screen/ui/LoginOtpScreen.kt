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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.textfield.InputField
import com.f19.resource.R
import androidx.compose.material3.Icon as Icon1

@Composable
fun LoginOtpScreen(
    onLoginWithOTP: () -> Unit = {},
    onLoginWithPassword: () -> Unit = {}
) {
    var text by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    // Kiểm tra lỗi khi người dùng nhập vào
    val error = when {
        text.isBlank() -> "Không để trống trường thông tin"
        text.length != 10 -> "Số điện thoại phải gồm 10 chữ số"
        text.any { char -> !char.isDigit() } -> "Số điện thoại chỉ chứa chữ số"
        else -> null
    }

    // Cập nhật khi người dùng thay đổi giá trị
    val onValueChange: (String) -> Unit = {
        text = it
        // Khi người dùng thay đổi, viền sẽ trở lại màu xanh
        if (showError) {
            showError = false // Hủy hiển thị lỗi khi có sự thay đổi
        }
    }

    val focusManager = LocalFocusManager.current // Focus manager
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var isPasswordVisible by remember { mutableStateOf(false) }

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
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Chào mừng bạn 👋", style = MaterialTheme.typography.headlineSmall.copy(color = Color.White))
                    Text("Mời bạn đăng nhập để sử dụng dịch vụ", style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray))
                    Spacer(modifier = Modifier.height(32.dp))

                    // Input trường Số điện thoại với validator
                    InputField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        textStyle = TextStyle(fontSize = 12.sp),
                        value = text,
                        onValueChange = onValueChange,
                        hint = "Nhập số điện thoại",
                        leadingIcon = {
                            Icon1(imageVector = Icons.Default.Phone, contentDescription = "Phone",modifier = Modifier.size(24.dp))

                        },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon1(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (isPasswordVisible) "Ẩn mật khẩu" else "Hiện mật khẩu",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        },
                        onClearClick = { text = "" },
                        keyboardType = KeyboardType.Password,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        validator = {
                            when {
                                it.isBlank() -> "Không để trống trường thông tin"
                                it.length != 10 -> "Số điện thoại phải gồm 10 chữ số"
                                it.any { char -> !char.isDigit() } -> "Số điện thoại chỉ chứa chữ số"
                                else -> null
                            }
                        },
                        showValidationError = showError && error != null,
                    )


                    Spacer(modifier = Modifier.height(35.dp))

                    // Button Đăng nhập bằng OTP
                    Button(
                        onClick = {
                            // Khi người dùng nhấn nút, bắt đầu validate
                            showError = true
                            if (error == null) {
                                onLoginWithOTP()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF7F00FF), Color(0xFFE100FF))
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Text("Đăng nhập bằng OTP", color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(35.dp))

                    Text("-------- Hoặc đăng nhâp bằng --------", color = Color.Gray)
                    Spacer(modifier = Modifier.height(31.dp))

                    // Icon mật khẩu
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
                }
            }
        }
    }
}
