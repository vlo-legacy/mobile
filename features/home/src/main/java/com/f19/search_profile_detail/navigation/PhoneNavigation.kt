package com.f19.search_profile_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.phone(
    navController: NavController
) {
    composable(route = Destination.Phone.path) {
        PhoneRouter(
            navController = navController,
        )
    }
}