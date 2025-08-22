package com.f19.general_setting.advanced_blocking.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.advancedBlocking(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.AdvancedBlocking.withArgsFormat(
            Destination.AdvancedBlocking.page,
        ),
        arguments = listOf(
            navArgument(Destination.AdvancedBlocking.page) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "truecaller://${Destination.AdvancedBlocking.path}/{${Destination.AdvancedBlocking.page}}"
        })
    ) {
        val page = it.arguments?.getString(Destination.AdvancedBlocking.page)
        AdvancedBlockingRouter(
            navController = navController,
            page = page ?: "",
            snackbarViewModel = snackbarViewModel
        )
    }
}