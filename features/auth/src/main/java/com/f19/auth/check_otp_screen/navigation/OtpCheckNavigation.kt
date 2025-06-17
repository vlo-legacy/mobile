package com.f19.auth.check_otp_screen.navigation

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
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.OtpCheck.withArgsFormat(
            Destination.OtpCheck.phoneNumber,
            Destination.OtpCheck.flow,
            Destination.OtpCheck.step
        ),
        arguments = listOf(
            navArgument(Destination.OtpCheck.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.OtpCheck.flow) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.OtpCheck.step) {
                type = NavType.StringType
                nullable = false
            }
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "truecaller://${Destination.OtpCheck.path}/{${Destination.OtpCheck.phoneNumber}}/{${Destination.OtpCheck.flow}}/{${Destination.OtpCheck.step}}"
        })
    ) {
        val phoneNumber = it.arguments?.getString(Destination.OtpCheck.phoneNumber)
        val flow = it.arguments?.getString(Destination.OtpCheck.flow)
        val step = it.arguments?.getString(Destination.OtpCheck.step)
        OtpCheckRouter(
            navController = navController,
            phoneNumber = phoneNumber ?: "",
            flow = flow ?: "",
            step = step ?: "",
            snackbarViewModel = snackbarViewModel
        )
    }
}