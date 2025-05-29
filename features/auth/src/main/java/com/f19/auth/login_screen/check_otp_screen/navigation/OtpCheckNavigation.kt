package com.f19.auth.login_screen.check_otp_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination

fun NavGraphBuilder.otpCheck(navController: NavController) {
    composable(
        route = Destination.OtpCheck.withArgsFormat(
            Destination.OtpCheck.phoneNumber,
            Destination.OtpCheck.step,
            Destination.OtpCheck.transactionId
        ),
        arguments = listOf(
            navArgument(Destination.OtpCheck.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.OtpCheck.step) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.OtpCheck.transactionId) {
                type = NavType.StringType
                nullable = false
            }
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "auth_app://{${Destination.OtpCheck.path}}/{${Destination.OtpCheck.phoneNumber}}/{${Destination.OtpCheck.step}}/{${Destination.OtpCheck.transactionId}}"
        })
    ) {
        val phoneNumber = it.arguments?.getString(Destination.OtpCheck.phoneNumber)
        val step = it.arguments?.getString(Destination.OtpCheck.step)
        val transactionId = it.arguments?.getString(Destination.OtpCheck.transactionId)
        OtpCheckRouter(
            navController = navController,
            phoneNumber = phoneNumber,
            step = step,
            transactionId = transactionId
        )
    }
}