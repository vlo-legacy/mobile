package com.f19.auth.sign_up_screen.sign_up.ui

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.navigation.NavController
import com.f19.auth.sign_up_screen.sign_up.ui.viewmodel.SignUpState
import com.f19.auth.sign_up_screen.sign_up.ui.viewmodel.SignUpViewModel
import com.f19.common.constants.Destination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    viewModel: SignUpViewModel = viewModel(),
    navController: NavController
) {
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val password by viewModel.password.collectAsState()
    val rePassword by viewModel.rePassword.collectAsState()
    val isFormValid by viewModel.isFormValid.collectAsState()
    val signUpState by viewModel.signUpState.collectAsState()

    LaunchedEffect(signUpState) {
        if (signUpState is SignUpState.Success) {
            // Ví dụ: chuyển sang màn OTP, truyền userId
            val userId = (signUpState as SignUpState.Success).data.data?.userId
            navController.navigate(Destination.LoginOtp.path)
        }
    }

    Box(Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.bg_sign_up),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(233.dp + WindowInsets.statusBars.asPaddingValues().calculateTopPadding()))
            Box(Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                .background(Color.White.copy(alpha = 0.1f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Tạo tài khoản", style = MaterialTheme.typography.headlineSmall.copy(color = Color.White))
                    Spacer(Modifier.height(32.dp))

                    // SĐT
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = viewModel::onPhoneNumberChange,
                        isError = signUpState is SignUpState.Error,
                        placeholder = { Text("Số điện thoại") },
                        leadingIcon = { Icon1(Icons.Default.Phone, contentDescription = null, tint = Color.Gray) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))

                    // Mật khẩu
                    OutlinedTextField(
                        value = password,
                        onValueChange = viewModel::onPasswordChange,
                        isError = signUpState is SignUpState.Error,
                        placeholder = { Text("Mật khẩu") },
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon1(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))

                    // Nhập lại mật khẩu
                    OutlinedTextField(
                        value = rePassword,
                        onValueChange = viewModel::onRePasswordChange,
                        isError = signUpState is SignUpState.Error,
                        placeholder = { Text("Nhập lại mật khẩu") },
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon1(Icons.Default.Lock, contentDescription = null, tint = Color.Gray) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Hiện lỗi nếu có
                    if (signUpState is SignUpState.Error) {
                        Text(
                            text = (signUpState as SignUpState.Error).message,
                            color = Color.Red,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(Modifier.height(32.dp))

                    // Nút Đăng ký
                    Button(
                        onClick = { viewModel.register() },
                        enabled = isFormValid && signUpState !is SignUpState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (signUpState is SignUpState.Loading) {
                            Text("Đang đăng ký...")
                        } else {
                            Text("Đăng ký")
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "Bạn đã có tài khoản? Đăng nhập",
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickable { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
