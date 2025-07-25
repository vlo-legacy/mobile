package com.f19.general_setting.user_guide.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.userGuide(
    navController: NavController,
) {
    composable(
        route = Destination.UserGuide.path,
    ) {
        UserGuideRouter(
            navController = navController,
        )
    }
} 