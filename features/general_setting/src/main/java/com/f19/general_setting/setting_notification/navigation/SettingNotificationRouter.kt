package com.f19.general_setting.setting_notification.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.setting_notification.ui.view.SettingNotificationScreen
import com.f19.general_setting.viewed_me.ui.view.ViewedMeScreen

@Composable
fun SettingNotificationRouter(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel
) {
    SettingNotificationScreen(
        navController = navController,
        viewModel = hiltViewModel()
//        snackbarViewModel = snackbarViewModel
    )
}