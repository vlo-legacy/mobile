package com.f19.message.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.message(
    navController: NavController
) {
    composable(route = Destination.Message.path) {
        MessageRouter(
            navController = navController,
        )
    }
}