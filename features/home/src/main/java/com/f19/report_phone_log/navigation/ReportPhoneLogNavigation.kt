package com.f19.report_phone_log.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.reportPhoneLog(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.ReportPhoneLog.withArgsFormat(Destination.CallLogAll.phoneNumber),
        arguments = listOf(
            navArgument(Destination.ReportPhoneLog.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "vlo_app://${Destination.ReportPhoneLog.path}/{${Destination.ReportPhoneLog.phoneNumber}}"
            }
        ),
    ) { backStackEntry ->
        val phoneNumber =
            backStackEntry.arguments?.getString(Destination.ReportPhoneLog.phoneNumber) ?: ""
        ReportPhoneLogRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel,
            phoneNumber=phoneNumber
        )
    }
} 