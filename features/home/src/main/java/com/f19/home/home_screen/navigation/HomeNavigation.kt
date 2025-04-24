package com.f19.home.home_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.home(
    navController: NavController
) {
    composable(route = Destination.Home.path) {
        HomeRouter(
            navController = navController,

        )
    }
}