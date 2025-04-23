package com.f19.auth.login_screen.log_in_otp_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.loginOtp(
    navController: NavController
) {
    composable(route = Destination.LoginOtp.path) {
        LoginOtpRoute(
            navController = navController,

        )
    }
}