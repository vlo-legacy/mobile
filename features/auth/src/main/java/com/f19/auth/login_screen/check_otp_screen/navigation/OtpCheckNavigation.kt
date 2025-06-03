package com.f19.auth.login_screen.check_otp_screen.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.otpCheck(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,) {
    composable(
        route = Destination.OtpCheck.withArgsFormat(
            Destination.OtpCheck.phoneNum,
        ),
        arguments = listOf(
            navArgument( Destination.OtpCheck.phoneNum) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern =
                "truecaller://{${Destination.OtpCheck.path}}/{${Destination.OtpCheck.phoneNum}}"
        })
    ) {
        val phoneNum = it.arguments?.getString(Destination.OtpCheck.phoneNum)
        val transactionId = it.arguments?.getString(Destination.OtpCheck.phoneNum)
        OtpCheckRouter(
            navController = navController,
            phoneNumber = phoneNum,
            transactionId = "2313",
            snackbarViewModel=snackbarViewModel
        )
    }
}