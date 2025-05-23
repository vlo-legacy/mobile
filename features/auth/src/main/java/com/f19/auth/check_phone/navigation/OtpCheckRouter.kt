package com.f19.auth.check_phone.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.auth.check_phone.ui.CheckPhoneScreen // Updated import
import com.f19.auth.check_phone.ui.viewmodel.CheckPhoneViewModel
import com.f19.auth.login_screen.check_otp_screen.ui.viewmodel.OtpCheckViewModel // Kept for now, can be removed if not needed
import com.f19.common.constants.Destination

@Composable
fun CheckPhoneRouter(
    navController: NavController,
    viewModel: CheckPhoneViewModel = hiltViewModel(), // Can be removed if not used
) {
    CheckPhoneScreen(
//        onContinue = { fullPhoneNumber ->
//            // Simulate verification logic (e.g., navigate to Home if phone number is valid)
//            navController.navigate(Destination.OtpCheck.path)
//        },
        navController = navController
    )
}