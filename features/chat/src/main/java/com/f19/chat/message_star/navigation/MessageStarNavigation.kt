package com.f19.chat.message_star.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.messageStar(
    navController: NavController,
) {
    composable(route = Destination.MessageStar.path) {
        MessageStarRouter(
            navController,
        )
    }
}