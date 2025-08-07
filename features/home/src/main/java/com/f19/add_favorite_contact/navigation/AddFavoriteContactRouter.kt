package com.f19.add_favorite_contact.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.add_favorite_contact.ui.view.AddFavoriteContactScreen
import com.f19.add_favorite_contact.ui.viewmodel.AddFavoriteContactViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel

@Composable
fun AddFavoriteContactRouter(
    navController: NavController,
    viewModel: AddFavoriteContactViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    AddFavoriteContactScreen(
        navController = navController,
        viewModel = viewModel
    )
} 