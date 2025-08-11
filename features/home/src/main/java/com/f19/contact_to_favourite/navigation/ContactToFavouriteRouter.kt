package com.f19.contact_to_favourite.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.contact_to_favourite.ui.view.ContactToFavouriteScreen
import com.f19.contact_to_favourite.ui.viewmodel.ContactToFavouriteViewModel

@Composable
fun ContactToFavouriteRouter(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
    viewModel: ContactToFavouriteViewModel = hiltViewModel(),
) {
    ContactToFavouriteScreen(
        viewModel = viewModel,
        navController = navController,
        snackbarViewModel = snackbarViewModel
    )
}