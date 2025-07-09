package com.f19.chat.create_message.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.createMessage(
    navController: NavController,
) {
    composable(route = Destination.CreateMessage.path) {
        CreateMessageRouter(
            navController,
        )
    }
}