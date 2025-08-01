package com.f19.call_log_all.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination

fun NavGraphBuilder.callLogAll(
    navController: NavController
) {
    composable(
        route = Destination.CallLogAll.withArgsFormat(Destination.CallLogAll.phoneNumber),
        arguments = listOf(
            navArgument(Destination.CallLogAll.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "vlo_app://${Destination.CallLogAll.path}/{${Destination.CallLogAll.phoneNumber}}"
            }
        )
    ) { backStackEntry ->
        val phoneNumber = backStackEntry.arguments?.getString(Destination.CallLogAll.phoneNumber) ?: ""
        CallLogAllRouter(
            navController = navController,
            phoneNumber = phoneNumber,
        )
    }
}