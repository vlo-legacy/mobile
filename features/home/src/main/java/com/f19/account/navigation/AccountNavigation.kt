package com.f19.account.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.account(
    navController: NavController
) {
    composable(route = Destination.Account.path) {
        AccountRouter(
            navController = navController,
        )
    }
}