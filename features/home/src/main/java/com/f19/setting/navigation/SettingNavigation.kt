package com.f19.setting.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.account.navigation.AccountRouter
import com.f19.common.constants.Destination

fun NavGraphBuilder.setting(
    navController: NavController
) {
    composable(route = Destination.Setting.path) {
        SettingRouter(
            navController = navController,
        )
    }
}