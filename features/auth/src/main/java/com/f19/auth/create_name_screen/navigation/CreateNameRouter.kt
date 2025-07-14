package com.f19.auth.create_name_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.create_name_screen.ui.view.CreateNameScreen
import com.f19.auth.create_name_screen.ui.viewmodel.CreateNameViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.VerifyOtpData

@Composable
fun CreateNameRouter(
    navController: NavController,
    phoneNumber: String?,
    snackbarViewModel: AppSnackbarViewModel,
    viewModel: CreateNameViewModel = hiltViewModel(),
    otp: String?,
    flow: String?,
) {
    // Lấy VerifyOtpResponse từ SavedStateHandle
    val verifyOtpData = navController.previousBackStackEntry?.savedStateHandle?.get<VerifyOtpData>("verifyOtp")


    CreateNameScreen(
        navController = navController,
        phoneNumber = phoneNumber,
        viewModel = viewModel,
        verifyOtpData = verifyOtpData,
        snackbarViewModel=snackbarViewModel,
        otp=otp,
        flow=flow
    )
}