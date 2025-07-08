package com.f19.chat.conversation.enter_password_mesage.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.enterPasswordMessage(
    navController: NavController,
) {
    composable(route = Destination.EnterPasswordMessage.path) {
        EnterPasswordMessageRouter(
            navController,
        )
    }
}