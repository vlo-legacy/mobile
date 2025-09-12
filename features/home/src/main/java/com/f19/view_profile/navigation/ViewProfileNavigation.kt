package com.f19.view_profile.navigation

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.viewProfile(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    // Route với phone number argument và from_dialog
    composable(
        route = Destination.ViewProfile.withArgsFormat(Destination.ViewProfile.phoneNumber,Destination.ViewProfile.contactId,Destination.ViewProfile.fromDialog),
        arguments = listOf(
            navArgument(Destination.ViewProfile.phoneNumber) {
                type = NavType.StringType
                nullable = true
            },
            navArgument(Destination.ViewProfile.contactId) {
                type = NavType.StringType
                nullable = true
            },
            navArgument(Destination.ViewProfile.fromDialog) {
                type = NavType.BoolType
                nullable = false  // BoolType không cho phép nullable
                defaultValue = false
            }
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "vlo_app://${Destination.ViewProfile.path}/{${Destination.ViewProfile.phoneNumber}}/{${Destination.ViewProfile.contactId}}/{${Destination.ViewProfile.fromDialog}}"
            }
        )
    ) { backStackEntry ->
        val phoneNumber = backStackEntry.arguments?.getString(Destination.ViewProfile.phoneNumber) ?: ""
        val contactId = backStackEntry.arguments?.getString(Destination.ViewProfile.contactId) ?: ""
        val fromDialog = backStackEntry.arguments?.getBoolean(Destination.ViewProfile.fromDialog) ?: false
        Log.d("HIASS AEM NavGraphBuilder",fromDialog.toString())
        ViewProfileRouter(
            navController = navController,
            phoneNumber = phoneNumber,
            fromDialog = fromDialog,
            contactId = contactId,
            snackbarViewModel= snackbarViewModel,
        )
    }
}