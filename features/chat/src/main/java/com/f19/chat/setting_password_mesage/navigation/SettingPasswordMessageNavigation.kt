package com.f19.chat.setting_password_mesage.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.settingPasswordMessage(
    navController: NavController,
) {
    composable(route = Destination.SettingPasswordMessage.path) {
        SettingPasswordMessageRouter(
            navController,
        )
    }
}