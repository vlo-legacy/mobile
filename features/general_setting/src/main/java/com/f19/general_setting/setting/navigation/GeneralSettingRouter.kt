package com.f19.general_setting.setting.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.general_setting.setting.ui.view.GeneralSettingScreen

@Composable
fun GeneralSettingRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    GeneralSettingScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}