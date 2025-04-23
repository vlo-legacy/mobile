package com.f19.auth.welcome_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.welcomeScreen(
    navController: NavController
) {
    composable(route = Destination.Welcome.path) {
        WelcomeRoute(
            navController = navController,
        )
    }
}