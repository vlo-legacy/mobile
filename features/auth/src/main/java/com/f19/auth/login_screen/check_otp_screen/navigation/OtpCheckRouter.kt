package com.f19.auth.login_screen.check_otp_screen.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.check_otp_screen.ui.view.OtpCheckScreen
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.model.response.CheckPhoneData

@Composable
fun OtpCheckRouter(
    navController: NavController,
    phoneNumber: String?,
    transactionId: String?,
    snackbarViewModel: AppSnackbarViewModel
) {
    val recipe = navController.previousBackStackEntry?.savedStateHandle?.get<CheckPhoneData>("checkPhoneData")
    OtpCheckScreen(
        navController = navController,
        phoneNumber = phoneNumber ?: "",
        transactionId = transactionId?: "",
        viewModel = hiltViewModel(),
        checkPhoneData = recipe,
        snackbarViewModel = snackbarViewModel,
    )
}