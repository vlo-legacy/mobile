package com.f19.contact_to_favourite.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.contactToFavourite(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.ContactToFavourite.path) {
        ContactToFavouriteRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel,
        )
    }
}