package com.f19.auth.login_screen.check_otp_screen.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.login_screen.check_otp_screen.ui.OtpCheckScreen
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel
import com.f19.common.constants.NavRoute
import com.f19.model.response.CheckPhoneData
import com.f19.model.response.CheckPhoneResponse

@Composable
fun OtpCheckRouter(
    navController: NavController,
    phoneNumber: String?,
    transactionId: String?,
) {
    val recipe = navController.previousBackStackEntry?.savedStateHandle?.get<CheckPhoneData>("checkPhoneData")
    OtpCheckScreen(
        viewModel = hiltViewModel(),
        phoneNumber = phoneNumber ?: "",
        navController = navController,
        transactionId = transactionId?: "",
        checkPhoneData = recipe
    )
}