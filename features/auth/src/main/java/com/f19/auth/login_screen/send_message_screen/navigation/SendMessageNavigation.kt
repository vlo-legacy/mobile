package com.f19.auth.login_screen.send_message_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.sendMessage(
    navController: NavController
) {
    composable(route = Destination.SentOtp.path) {
        SendMessageRouter(
            navController = navController,
        )
    }
}