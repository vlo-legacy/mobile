package com.f19.auth.login_screen.log_in_otp_screen.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel.LoginOtpViewModel
import com.f19.resource.R
import androidx.compose.material3.Icon as Icon1

@Composable
fun LoginOtpScreen(
    onLoginWithOTP: () -> Unit = {},
    onLoginWithPassword: () -> Unit = {},
    viewModel: LoginOtpViewModel = viewModel()
) {
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val isError by viewModel.isError.collectAsState()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(modifier = Modifier.fillMaxSize()) {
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

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = viewModel::onPhoneNumberChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged {
                                if (!it.isFocused) viewModel.onPhoneFocusLost()
                            },
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("Số điện thoại") },
                        leadingIcon = {
                            Icon1(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Số điện thoại",
                                tint = if (isError) Color.Red else Color.Gray
                            )
                        },
                        isError = isError,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                            focusedBorderColor = if (isError) Color.Red else Color.White,
                            errorBorderColor = Color.Red,
                            errorLeadingIconColor = Color.Red,
                            cursorColor = Color.White
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    if (isError) {
                        Text(
                            text = "Số điện thoại không được để trống",
                            color = Color.Red,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 6.dp).align(Alignment.Start)
                        )
                    }

                    Spacer(modifier = Modifier.height(35.dp))

                    Button(
                        onClick = onLoginWithOTP,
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

@Preview(showBackground = true)
@Composable
fun LoginOtpScreenPreview() {
    LoginOtpScreen()
}
