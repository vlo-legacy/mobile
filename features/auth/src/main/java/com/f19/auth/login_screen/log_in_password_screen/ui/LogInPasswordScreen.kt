package com.piashcse.hilt_mvvm_compose_movie.ui.screens.sign_in

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel.LoginPasswordViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.f19.resource.R
import androidx.compose.material3.Icon as Icon1
import androidx.lifecycle.viewmodel.compose.viewModel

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
                        style = MaterialTheme.typography.headlineSmall.copy(color = Color.White)
                    )

                    Text(
                        text = "Mời bạn đăng nhập để sử dụng dịch vụ",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { viewModel.onPhoneNumberChange(it) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("Số điện thoại") },
                        leadingIcon = {
                            Icon1(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Số điện thoại",
                                tint = Color.Gray
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Gray,
                            focusedBorderColor = Color.White,
                            cursorColor = Color.White // con trỏ
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // TextField mật khẩu
                    OutlinedTextField(
                        value = password,
                        onValueChange = { viewModel.onPasswordChange(it) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("Mật khẩu") },
                        leadingIcon = {
                            Icon1(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Mật khẩu",
                                tint = Color.Gray
                            )
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                            focusedBorderColor = if (isError) Color.Red else Color.White,
                            cursorColor = Color.White // con trỏ
                        ),
                        isError = isError,
                        trailingIcon = {
                            if (isError) {
                                Icon1(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = "Lỗi",
                                    tint = Color.Red
                                )
                            }
                        }
                    )

                    if (isError) {
                        Text(
                            text = "Số điện thoại hoặc mật khẩu không đúng",
                            color = Color.Red,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .align(Alignment.Start)
                        )
                    }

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

                    // Button đăng nhập
                    Button(
                        onClick = {
                            if (phoneNumber.isNotBlank() && password.isNotBlank()) {
                                viewModel.onLogin()
                                onLogin()
                            } else {
                                viewModel.onPhoneNumberChange(phoneNumber) // Validate
                                viewModel.onPasswordChange(password) // Validate
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF7F00FF)
                        )
                    ) {
                        Text("Đăng nhập", color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Bạn chưa có tài khoản? Đăng ký",
                        color = Color.White,
                        modifier = Modifier.clickable { /* Xử lý đăng ký */ }
                    )
                }
            }
        }
    }
}
