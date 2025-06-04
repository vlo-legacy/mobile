package com.f19.auth.login_screen.create_name_screen.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.create_name_screen.ui.CreateNameScreen
import com.f19.auth.login_screen.create_name_screen.ui.viewmodel.CreateNameViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.CheckPhoneData
import com.f19.model.response.VerifyOtpData
import com.f19.model.response.VerifyOtpResponse

@Composable
fun CreateNameRouter(
    navController: NavController,
    phoneNumber: String?,
    transactionId: String?,
    sessionToken: String?,
    snackbarViewModel: AppSnackbarViewModel,
    viewModel: CreateNameViewModel = hiltViewModel(),
) {
    // Lấy VerifyOtpResponse từ SavedStateHandle
    val verifyOtpData = navController.previousBackStackEntry?.savedStateHandle?.get<VerifyOtpData>("verifyOtp")

    // Debug giá trị và các key trong SavedStateHandle
    println("CreateNameRouter: phoneNumber=$phoneNumber, transactionId=$transactionId, sessionToken=$sessionToken")
    println("VerifyOtpResponse: $verifyOtpData")
    println("SavedStateHandle keys: ${navController.previousBackStackEntry?.savedStateHandle?.keys()}")

    CreateNameScreen(
        navController = navController,
        phoneNumber = phoneNumber,
        transactionId = transactionId,
        sessionToken = sessionToken,
        viewModel = viewModel,
        verifyOtpData = verifyOtpData,
        snackbarViewModel=snackbarViewModel,
    )
}