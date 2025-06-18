package com.f19.auth.create_name_screen.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.createName(navController: NavController,snackbarViewModel: AppSnackbarViewModel,) {
    composable(
        route = Destination.CreateName.withArgsFormat(
            Destination.CreateName.phoneNumber,
            Destination.CreateName.idCreate,
        ),
        arguments = listOf(
            navArgument(Destination.CreateName.phoneNumber) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.CreateName.idCreate) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "create_name://${Destination.CreateName.path}/{${Destination.CreateName.phoneNumber}}/{${Destination.CreateName.idCreate}}"
        })
    ) { backStackEntry ->
        val phoneNumber = backStackEntry.arguments?.getString(Destination.CreateName.phoneNumber) ?: ""
        val idCreate = backStackEntry.arguments?.getString(Destination.CreateName.idCreate) ?: ""

        CreateNameRouter(
            navController = navController,
            idCreate=idCreate,
            phoneNumber=phoneNumber,
            snackbarViewModel=snackbarViewModel,
        )
    }
}