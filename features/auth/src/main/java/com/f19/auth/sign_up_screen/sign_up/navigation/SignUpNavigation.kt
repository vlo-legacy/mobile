package com.f19.auth.sign_up_screen.sign_up.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.auth.welcome_screen.navigation.WelcomeRoute
import com.f19.common.constants.Destination

fun NavGraphBuilder.signUpScreen(
    navController: NavController
) {
    composable(route = Destination.SignUp.path) {
        SignUpRoute(
            navController = navController,
        )
    }
}