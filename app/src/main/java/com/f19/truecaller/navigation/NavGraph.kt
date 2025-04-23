package com.f19.truecaller.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.navigation
import com.f19.auth.welcome_screen.navigation.welcomeScreen
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.favorite.navigation.favoriteScreen
import com.f19.profile.navigation.profileScreen
import com.f19.quotedetail.navigation.quoteDetailScreen
import com.f19.quotes.navigation.quotesScreen



@Composable
fun NavGraph(
    navHostController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navHostController,
        startDestination = Destination.Welcome.path,
        modifier = modifier,
    ) {
        welcomeScreen(navController = navHostController)
        navigation(
            startDestination = Destination.Quotes.path,
            route = NavRoute.HomeRoute.route
        ) {
            quotesScreen(navController = navHostController)
            favoriteScreen(navController = navHostController)
            profileScreen(navController = navHostController)
        }
    }
}