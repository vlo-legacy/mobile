package com.f19.auth.check_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.check_otp_screen.ui.view.OtpCheckScreen
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.CheckPhoneData

@Composable
fun OtpCheckRouter(
    navController: NavController,
    phoneNumber: String,
    flow: String,
    step: String,
    snackbarViewModel: AppSnackbarViewModel
) {
    OtpCheckScreen(
        navController = navController,
        phoneNumber = phoneNumber,
        flow = flow,
        step = step,
        viewModel = hiltViewModel(),
        snackbarViewModel = snackbarViewModel
    )
}