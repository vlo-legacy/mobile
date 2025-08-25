package com.f19.add_contact.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.addContact(
    navController: NavController, 
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.AddContact.withArgsFormat(Destination.AddContact.phoneNumber),
        arguments = listOf(
            navArgument(Destination.AddContact.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "vlo_app://${Destination.AddContact.path}/{${Destination.AddContact.phoneNumber}}"
            }
        ),
    ) { backStackEntry ->
        val phoneNumber =
            backStackEntry.arguments?.getString(Destination.ReportPhoneLog.phoneNumber) ?: ""
        AddContactRouter(
            phoneNumber=phoneNumber,
            navController = navController, 
            snackbarViewModel = snackbarViewModel,
        )
    }
} 