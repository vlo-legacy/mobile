package com.f19.auth.login_screen.create_name_screen.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.createName(navController: NavController,snackbarViewModel: AppSnackbarViewModel,) {
    composable(
        route = Destination.CreateName.withArgsFormat(
            Destination.CreateName.phoneNumber,
            Destination.CreateName.transactionId,
            Destination.CreateName.sessionToken
        ),
        arguments = listOf(
            navArgument(Destination.CreateName.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.CreateName.transactionId) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument(Destination.CreateName.sessionToken) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "create_name://${Destination.CreateName.path}/{${Destination.CreateName.phoneNumber}}/{${Destination.CreateName.transactionId}}/{${Destination.CreateName.sessionToken}}"
        })
    ) { backStackEntry ->
        val phoneNumber = backStackEntry.arguments?.getString(Destination.CreateName.phoneNumber) ?: ""
        val transactionId = backStackEntry.arguments?.getString(Destination.CreateName.transactionId) ?: ""
        val sessionToken = backStackEntry.arguments?.getString(Destination.CreateName.sessionToken) ?: ""

        // Log để debug
        println("createName NavGraph: phoneNumber=$phoneNumber, transactionId=$transactionId, sessionToken=$sessionToken")

        CreateNameRouter(
            navController = navController,
            transactionId=transactionId,
            phoneNumber=phoneNumber,
            sessionToken=sessionToken,
            snackbarViewModel=snackbarViewModel,
        )
    }
}