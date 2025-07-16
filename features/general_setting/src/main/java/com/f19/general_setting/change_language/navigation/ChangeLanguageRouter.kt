package com.f19.general_setting.change_language.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.block_manage.ui.view.BlockManageScreen
import com.f19.general_setting.change_language.ui.view.ChangeLanguageScreen

@Composable
fun ChangeLanguageRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    ChangeLanguageScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}