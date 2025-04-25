package com.f19.auth.sign_up_screen.sign_up_otp.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination

fun NavGraphBuilder.signUpOtpScreen(
    navController: NavController,
) {
    composable(
        route = Destination.SignUpOtp.withArgsFormat(
            Destination.SignUpOtp.phone
        ),
        arguments = listOf(
            navArgument(Destination.SignUpOtp.phone) {
                type = NavType.StringType
                nullable = false
            },
        ),
    ) {
        val phone = it.arguments?.getString(Destination.SignUpOtp.phone)
        SignUpOtpRoute(
            navController = navController,
            phone = phone.toString()
        )
    }
}