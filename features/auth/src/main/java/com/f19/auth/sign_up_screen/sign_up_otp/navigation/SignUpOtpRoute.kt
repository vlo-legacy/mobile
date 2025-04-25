package com.f19.auth.sign_up_screen.sign_up_otp.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.sign_up_screen.sign_up_otp.ui.SignUpOtpScreen
import com.f19.auth.sign_up_screen.sign_up_otp.ui.viewmodel.SignUpOtpViewModel

@Composable
fun SignUpOtpRoute(
    navController: NavController,
    viewModel: SignUpOtpViewModel = hiltViewModel(),
    phone:String
) {
    SignUpOtpScreen(
        viewModel = viewModel,
        phoneNumber = phone,
        navController= navController
    )

}