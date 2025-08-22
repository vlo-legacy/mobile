package com.f19.general_setting.list_block.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.general_setting.list_block.ui.view.ListBlockScreen

@Composable
fun ListBlockRouter(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel
) {
    ListBlockScreen(
        navController = navController,
        viewModel = hiltViewModel(),
        snackbarViewModel = snackbarViewModel
    )
}