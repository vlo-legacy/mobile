package com.f19.view_profile.navigation

import com.f19.view_profile.ui.view.ViewProfileScreen
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.view_profile.ui.viewmodel.ViewProfileScreenViewModel

@Composable
fun ViewProfileRouter(
    navController: NavController,
    phoneNumber: String = "",
    contactId: String = "",
    fromDialog: Boolean = false,
    viewModel: ViewProfileScreenViewModel = hiltViewModel(),
    snackbarViewModel: AppSnackbarViewModel,
) {
    ViewProfileScreen(
        viewModel = viewModel,
        navController = navController,
        phoneNumber = phoneNumber,
        contactId = contactId,
        fromDialog = fromDialog,
        isInActivity = false, // Đang chạy trong navigation graph
//                snackbarViewModel=snackbarViewModel
    )
}