package com.f19.general_setting.contact_request_detail.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.change_language.ui.view.ChangeLanguageScreen
import com.f19.general_setting.contact_request_detail.ui.view.ContactRequestDetailScreen

@Composable
fun ContactRequestDetailRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    ContactRequestDetailScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}