package com.f19.general_setting.add_black_list_account_number.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.black_list_account_number.ui.view.AddBlackListScreen
import com.f19.general_setting.black_list_account_number.ui.view.BlackListScreen

@Composable
fun AddBlackListRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    AddBlackListScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}