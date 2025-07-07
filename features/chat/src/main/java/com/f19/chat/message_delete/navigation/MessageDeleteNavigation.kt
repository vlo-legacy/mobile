package com.f19.chat.message_delete.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.messageDelete(
    navController: NavController,
) {
    composable(route = Destination.MessageDelete.path) {
        MessageDeleteRouter(
            navController,
        )
    }
}