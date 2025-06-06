package com.f19.policy.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.policy(
    navController: NavController
) {
    composable(route = Destination.Policy.path) {
        PolicyRouter(
            navController = navController,
        )
    }
}