package com.f19.chat.create_password_mesage.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.createPasswordMessage(
    navController: NavController,
) {
    composable(route = Destination.CreatePasswordMessage.path) {
        CreatePasswordMessageRouter(
            navController,
        )
    }
}