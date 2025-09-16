package com.f19.add_contact.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.add_contact.ui.view.AddContactScreen
import com.f19.add_contact.ui.viewmodel.AddContactScreenViewModel
import com.f19.add_favorite_contact.ui.view.AddFavoriteContactScreen
import com.f19.add_favorite_contact.ui.viewmodel.AddFavoriteContactViewModel
import com.f19.common.snackbarhost.AppSnackbarViewModel

@Composable
fun AddContactRouter(
    phoneNumber:String,
    navController: NavController,
    fromDialog: Boolean = false,
    viewModel: AddContactScreenViewModel = hiltViewModel(),
//    snackbarViewModel: AppSnackbarViewModel,
) {
    AddContactScreen(
        phoneNumber=phoneNumber,
        navController = navController,
        viewModel = viewModel,
        fromDialog=fromDialog,
//        snackbarViewModel=snackbarViewModel
    )
} 