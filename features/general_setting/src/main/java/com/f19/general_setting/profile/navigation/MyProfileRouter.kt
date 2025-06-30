package com.f19.general_setting.profile.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.list_block.ui.view.ListBlockScreen
import com.f19.general_setting.profile.ui.screen.MyProfileScreen

@Composable
fun MyProfileRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    MyProfileScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}