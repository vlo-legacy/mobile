package com.f19.favorite.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.favoriteScreen(navController: NavController) {
    composable(route = Destination.Favorite.path) {
        FavoriteRoute(navController = navController)
    }
}