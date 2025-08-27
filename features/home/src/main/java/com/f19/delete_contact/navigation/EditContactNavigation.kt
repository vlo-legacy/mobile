package com.f19.delete_contact.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.editContact(
    navController: NavController, 
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.EditContact.withArgsFormat(Destination.EditContact.phoneNumber,Destination.EditContact.firstName,Destination.EditContact.lastName),
        arguments = listOf(
            navArgument(Destination.EditContact.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.EditContact.firstName) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.EditContact.lastName) {
                type = NavType.StringType
                nullable = false
            }
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "vlo_app://${Destination.EditContact.path}/{${Destination.EditContact.phoneNumber}}/{${Destination.EditContact.firstName}}/{${Destination.EditContact.lastName}}"
            }
        ),
    ) { backStackEntry ->
        val phoneNumber =
            backStackEntry.arguments?.getString(Destination.EditContact.phoneNumber) ?: ""
        val firstName =
            backStackEntry.arguments?.getString(Destination.EditContact.firstName) ?: ""
        val lastName =
            backStackEntry.arguments?.getString(Destination.EditContact.lastName) ?: ""
        EditContactRouter(
            phoneNumber=phoneNumber,
            firstName=firstName,
            lastName=lastName,
            navController = navController, 
            snackbarViewModel = snackbarViewModel,
        )
    }
} 