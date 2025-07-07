package com.f19.view_profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination

fun NavGraphBuilder.viewProfile(
    navController: NavController
) {
    composable(
        route = Destination.ViewProfile.path,
        deepLinks = listOf(navDeepLink {
            uriPattern = "vlo_app://${Destination.ViewProfile.path}"
        })
    ) {
        ViewProfileRouter(
            navController = navController,
        )
    }
}