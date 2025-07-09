package com.f19.general_setting.setting_notification.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.settingNotification(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.SettingNotification.path,
    ) {
        SettingNotificationRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}