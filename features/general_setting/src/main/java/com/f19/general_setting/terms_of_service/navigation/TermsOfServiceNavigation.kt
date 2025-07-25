package com.f19.general_setting.terms_of_service.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.termsOfService(
    navController: NavController,
) {
    composable(
        route = Destination.TermsOfService.path,
    ) {
        TermsOfServiceRouter(
            navController = navController,
        )
    }
} 