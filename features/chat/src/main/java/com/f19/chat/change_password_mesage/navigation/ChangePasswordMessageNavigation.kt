package com.f19.chat.change_password_mesage.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.changePasswordMessage(
    navController: androidx.navigation.NavController
) {
    composable(route = Destination.ChangePasswordMessage.path) {
        ChangePasswordMessageRouter(
            navController = navController
        )
    }
} 