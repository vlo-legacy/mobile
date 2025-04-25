package com.f19.auth.login_screen.log_in_password_screen.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.f19.auth.login_screen.log_in_password_screen.ui.viewmodel.LoginPasswordViewModel
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.textfield.InputField
import com.f19.resource.R
import androidx.compose.material3.Icon as Icon1

@Preview(showBackground = true)
@Composable
fun LoginPasswordScreenPreview() {
    LoginPasswordScreen(
        onLogin = {},
        onBack = {},
        onForgotPassword = {}
    )
}

@Composable
fun LoginPasswordScreen(
    onLogin: () -> Unit,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginPasswordViewModel = viewModel() // Hilt ViewModel Injection
) {
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val password by viewModel.password.collectAsState()
    val isError by viewModel.isError.collectAsState()
    val rememberMe by viewModel.rememberMe.collectAsState()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val focusManager = LocalFocusManager.current // Focus manager
    var isPasswordVisible by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { // Detect tap gesture to unfocus
                detectTapGestures {
                    focusManager.clearFocus() // Unfocus khi chạm ra ngoài
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_login),
                contentDescription = "Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Spacer(modifier = Modifier.height(233.dp + statusBarHeight))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                        )
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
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
                                Icon1(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "Phone",
                                    modifier = Modifier.size(20.dp)
                                )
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
                            showValidationError = isError && errorMessage != null
                        )

                        Spacer(modifier = Modifier.height(30.dp))

                        InputField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            textStyle = TextStyle(fontSize = 12.sp),
                            value = password,
                            onValueChange = { viewModel.onPasswordChange(it) },
                            hint = "Nhập mật khẩu",
                            leadingIcon = {
                                Icon1(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Password",
                                    modifier = Modifier.size(20.dp)
                                )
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
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            onClearClick = { viewModel.onPasswordChange("") },
                            keyboardType = KeyboardType.Password,
                            validator = {
                                when {
                                    it.isBlank() -> "Không để trống trường thông tin"
                                    it.length < 6 -> "Mật khẩu phải ít nhất 6 ký tự"
                                    else -> null
                                }
                            },
                            showValidationError = isError && errorMessage != null
                        )


                        Spacer(modifier = Modifier.height(16.dp))

                        // Row ghi nhớ đăng nhập và quên mật khẩu
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = rememberMe,
                                    onCheckedChange = { viewModel.onRememberMeChange(it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = Color(0xFF7F00FF),
                                        uncheckedColor = Color.Gray
                                    )
                                )
                                Text(
                                    text = "Ghi nhớ đăng nhập",
                                    color = Color.White,
                                    modifier = Modifier.clickable { viewModel.onRememberMeChange(!rememberMe) }
                                )
                            }

                            Text(
                                text = "Quên mật khẩu?",
                                color = Color(0xFF7F00FF),
                                modifier = Modifier.clickable(onClick = onForgotPassword)
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        GradientButton(
                            text = "Đăng nhập",
                            gradient = Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF8A2BE2),
                                    Color(0xFFDA70D6)
                                )
                            ),
                            onClick = {
                                if (viewModel.validate()) {
                                    viewModel.onLogin()
                                    onLogin()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                                .height(50.dp)
                        )
                        // Button đăng nhập

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f) // ⬅️ Chiếm hết chiều cao còn lại

                        )

                        Text(
                            text = buildAnnotatedString {
                                withStyle(style = SpanStyle(color = Color.White)) {
                                    append("Bạn chưa có tài khoản? ")
                                }
                                withStyle(style = SpanStyle(color = Color(0xFF7F00FF))) { // tím
                                    append("Đăng ký")
                                }
                            },
                            modifier = Modifier.clickable { }
                        )
                    }
                }
            }
        }
    }
}
