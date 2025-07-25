package com.f19.general_setting.privacy_policy.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.privacyPolicy(
    navController: NavController,
) {
    composable(
        route = Destination.PrivacyPolicy.path,
    ) {
        PrivacyPolicyRouter(
            navController = navController,
        )
    }
} 