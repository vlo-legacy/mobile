package com.f19.auth.login_screen.sent_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.sent_otp_screen.ui.SentOtpScreen
import com.f19.auth.login_screen.sent_otp_screen.ui.viewmodel.SentOtpViewModel

@Composable
fun SentOtpRouter(
    navController: NavController,
    viewModel: SentOtpViewModel = hiltViewModel(),
) {
    SentOtpScreen(
        navController = navController,
        viewModel = viewModel
    )
}