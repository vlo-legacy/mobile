package com.f19.chat.message_archive.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.messageArchive(
    navController: NavController,
) {
    composable(route = Destination.MessageArchive.path) {
        MessageArchiveRouter(
            navController,
        )
    }
}