package com.f19.add_contact.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.addContact(
    navController: NavController, 
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.AddContact.path) {
        AddContactRouter(
            navController = navController, 
            snackbarViewModel = snackbarViewModel,
        )
    }
} 