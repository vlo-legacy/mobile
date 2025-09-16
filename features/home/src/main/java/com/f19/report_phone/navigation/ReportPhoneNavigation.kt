package com.f19.report_phone.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.report_phone.ui.viewmodel.ReportPhoneViewModel

fun NavGraphBuilder.reportPhone(
    navController: NavController,
//    snackbarViewModel:AppSnackbarViewModel
) {
    composable(
        route = Destination.ReportPhone.withArgsFormat(Destination.ReportPhone.phoneNumber),
        arguments = listOf(
            navArgument(Destination.ReportPhone.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "truecaller://${Destination.ReportPhone.path}/{${Destination.ReportPhone.phoneNumber}}"
            }
        )
    ) {
        val phoneNumber = it.arguments?.getString(Destination.ReportPhone.phoneNumber)
        
        ReportPhoneRouter(
            navController = navController,
            phoneNumber = phoneNumber.toString(),
//            snackbarViewModel=snackbarViewModel
        )
    }
} 