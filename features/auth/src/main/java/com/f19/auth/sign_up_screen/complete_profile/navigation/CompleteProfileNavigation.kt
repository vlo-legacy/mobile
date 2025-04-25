package com.f19.auth.sign_up_screen.complete_profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.auth.sign_up_screen.sign_up.navigation.SignUpRoute
import com.f19.common.constants.Destination

fun NavGraphBuilder.completeProfileScreen(
    navController: NavController
) {
    composable(route = Destination.CompleteProfile.path) {
        CompleteProfileRoute(
            navController = navController,
        )
    }
}