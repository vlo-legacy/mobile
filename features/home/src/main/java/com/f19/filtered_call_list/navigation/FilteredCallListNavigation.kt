package com.f19.filtered_call_list.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.filteredCallList(
    navController: NavController,
    snackbarViewModel:AppSnackbarViewModel
) {
    composable(
        route = Destination.FilteredCallList.withArgsFormat(Destination.FilteredCallList.page),
        arguments = listOf(
            navArgument(Destination.FilteredCallList.page) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "vlo://${Destination.FilteredCallList.path}/{${Destination.FilteredCallList.page}}"
            }
        )
    ) {
        val page = it.arguments?.getString(Destination.FilteredCallList.page)
        FilteredCallListRouter(
            navController = navController,
            page = page.toString(),
            snackbarViewModel=snackbarViewModel
        )
    }
} 