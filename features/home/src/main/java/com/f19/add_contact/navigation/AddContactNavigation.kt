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
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.AddContact.withArgsFormat(Destination.AddContact.phoneNumber,Destination.AddContact.fromDialog),
        arguments = listOf(
            navArgument(Destination.AddContact.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.AddContact.fromDialog) {
                type = NavType.BoolType
                nullable = false  // BoolType không cho phép nullable
                defaultValue = false
            }
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "vlo_app://${Destination.AddContact.path}/{${Destination.AddContact.phoneNumber}}/{${Destination.AddContact.fromDialog}}"
            }
        ),
    ) { backStackEntry ->
        val phoneNumber =
            backStackEntry.arguments?.getString(Destination.AddContact.phoneNumber) ?: ""
        val fromDialog = backStackEntry.arguments?.getBoolean(Destination.AddContact.fromDialog) ?: false
        AddContactRouter(
            phoneNumber=phoneNumber,
            navController = navController,
            fromDialog = fromDialog,
//            snackbarViewModel = snackbarViewModel,
        )
    }
} 