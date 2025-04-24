package com.f19.auth.login_screen.log_in_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.log_in_password_screen.ui.viewmodel.LoginPasswordViewModel
import com.f19.auth.login_screen.log_in_password_screen.ui.LoginPasswordScreen

@Composable
fun LoginPasswordRoute(
    navController: NavController,
    viewModel: LoginPasswordViewModel = hiltViewModel(),
) {
    LoginPasswordScreen(
        viewModel = viewModel,
        onLogin = {},
        onForgotPassword ={},
        onBack = {},
    )
}