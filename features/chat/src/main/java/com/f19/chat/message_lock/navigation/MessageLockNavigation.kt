package com.f19.chat.message_lock.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.messageLock(
    navController: NavController,
) {
    composable(route = Destination.MessageLock.path) {
        MessageLockRouter(
            navController,
        )
    }
}