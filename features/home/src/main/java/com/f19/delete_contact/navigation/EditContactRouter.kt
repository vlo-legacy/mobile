package com.f19.delete_contact.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.delete_contact.ui.viewmodel.EditContactScreenViewModel
import com.f19.delete_contact.ui.view.EditContactScreen

@Composable
fun EditContactRouter(
    phoneNumber:String,
    firstName:String,
    lastName:String,
    navController: NavController,
    viewModel: EditContactScreenViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    EditContactScreen(
        phoneNumber=phoneNumber,
        firstName=firstName,
        lastName=lastName,
        navController = navController,
        viewModel = viewModel,
        snackbarViewModel=snackbarViewModel
    )
} 