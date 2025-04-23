package com.f19.auth.login_screen.log_in_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.piashcse.hilt_mvvm_compose_movie.ui.screens.sign_in.OtpCheckScreen

@Composable
fun OtpCheckRouter(
    navController: NavController,
    viewModel: OtpCheckViewModel = hiltViewModel(),
) {
    OtpCheckScreen(
        viewModel = viewModel,
        onResendCode = {},
        phoneNumber = "0386113227",
        onVerify = {}
    )
}