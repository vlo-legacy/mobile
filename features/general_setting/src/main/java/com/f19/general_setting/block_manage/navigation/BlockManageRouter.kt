package com.f19.general_setting.block_manage.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.general_setting.block_manage.ui.view.BlockManageScreen
import com.f19.general_setting.setting.ui.view.GeneralSettingScreen

@Composable
fun BlockManageRouter(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel
) {
    BlockManageScreen(
        navController = navController,
        viewModel = hiltViewModel(),
        snackbarViewModel = snackbarViewModel
    )
}