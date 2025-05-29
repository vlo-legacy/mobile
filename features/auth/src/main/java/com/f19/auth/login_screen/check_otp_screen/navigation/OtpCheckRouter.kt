package com.f19.auth.login_screen.check_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.check_otp_screen.ui.OtpCheckScreen
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel

@Composable
fun OtpCheckRouter(
    navController: NavController,
    phoneNumber: String?,
    step: String?,
    transactionId: String?,
    viewModel: OtpCheckViewModel = hiltViewModel(),
) {
    OtpCheckScreen(
        viewModel = viewModel,
        onResendCode = {},
        phoneNumber = phoneNumber ?: "", // Giá trị mặc định nếu phoneNumber là null
        step = step ?: "", // Giá trị mặc định nếu step là null
        transactionId = transactionId ?: "", // Giá trị mặc định nếu transactionId là null
        navController = navController
    )
}