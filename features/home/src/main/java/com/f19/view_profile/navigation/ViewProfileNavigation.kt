package com.f19.view_profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination

fun NavGraphBuilder.viewProfile(
    navController: NavController
) {
    // Route với phone number argument
    composable(
        route = Destination.ViewProfile.withArgsFormat(Destination.ViewProfile.phoneNumber),
        arguments = listOf(
            navArgument(Destination.ViewProfile.phoneNumber) {
                type = NavType.StringType
                nullable = false
            }
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "vlo_app://${Destination.ViewProfile.path}/{${Destination.ViewProfile.phoneNumber}}"
            }
        )
    ) { backStackEntry ->
        val phoneNumber = backStackEntry.arguments?.getString(Destination.ViewProfile.phoneNumber) ?: ""
        ViewProfileRouter(
            navController = navController,
            phoneNumber = phoneNumber
        )
    }
    
    // Route không có argument (cho deep link vlo_app://view_profile)
    composable(
        route = Destination.ViewProfile.path,
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "vlo_app://${Destination.ViewProfile.path}"
            }
        )
    ) {
        ViewProfileRouter(
            navController = navController,
            phoneNumber = ""
        )
    }
}