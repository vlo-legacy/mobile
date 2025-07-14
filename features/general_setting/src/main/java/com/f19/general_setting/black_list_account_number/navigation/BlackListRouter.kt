package com.f19.general_setting.black_list_account_number.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.black_list_account_number.ui.view.BlackListScreen
import com.f19.general_setting.block_manage.ui.view.BlockManageScreen

@Composable
fun BlackListRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    BlackListScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}