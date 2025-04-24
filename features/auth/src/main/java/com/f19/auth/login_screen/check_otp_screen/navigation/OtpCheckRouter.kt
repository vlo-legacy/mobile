package com.f19.auth.login_screen.log_in_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.check_otp_screen.ui.OtpCheckScreen
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.common.constants.Destination

@Composable
fun OtpCheckRouter(
    navController: NavController,
    viewModel: OtpCheckViewModel = hiltViewModel(),
) {
    OtpCheckScreen(
        viewModel = viewModel,
        onResendCode = {},
        phoneNumber = "0386113227",
        onVerify = {
            navController.navigate(Destination.Home.path)
        }
    )
}