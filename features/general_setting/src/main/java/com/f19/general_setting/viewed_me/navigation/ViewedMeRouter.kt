package com.f19.general_setting.viewed_me.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.profile.ui.view.MyProfileScreen
import com.f19.general_setting.viewed_me.ui.view.ViewedMeScreen

@Composable
fun ViewedMeRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    ViewedMeScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}