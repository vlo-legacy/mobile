package com.f19.auth.login_screen.log_in_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.log_in_otp_screen.ui.LoginOtpScreen
import com.f19.auth.login_screen.log_in_otp_screen.ui.viewmodel.LoginOtpViewModel
import com.f19.common.constants.Destination

@Composable
fun LoginOtpRoute(
    navController: NavController,
    viewModel: LoginOtpViewModel = hiltViewModel(),
) {
    LoginOtpScreen(
        viewModel = viewModel,
        onLoginWithPassword = {
            navController.navigate(Destination.LoginPassword.path)
        },
        onLoginWithOTP = {
            navController.navigate(Destination.OtpCheck.path)
        }
    )

}