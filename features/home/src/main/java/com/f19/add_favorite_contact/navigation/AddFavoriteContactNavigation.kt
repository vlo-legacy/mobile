package com.f19.add_favorite_contact.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.addFavoriteContact(
    navController: NavController, 
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.AddFavoriteContact.path) {
        AddFavoriteContactRouter(
            navController = navController, 
            snackbarViewModel = snackbarViewModel,
        )
    }
} 