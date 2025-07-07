package com.f19.chat.message_setting.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.messageSetting(
    navController: NavController,
) {
    composable(route = Destination.MessageSetting.path) {
        MessageSettingRouter(
            navController,
        )
    }
}