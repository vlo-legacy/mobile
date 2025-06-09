package com.f19.home_container.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.homeContainer(
    navController: NavController
) {

    composable(route = Destination.HomeContainer.path) {
        HomeContainerRouter(
            navController = navController,
        )
    }

}