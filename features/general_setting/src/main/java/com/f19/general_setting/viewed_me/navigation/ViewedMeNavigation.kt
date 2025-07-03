package com.f19.general_setting.viewed_me.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.viewedMe(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.ViewedMe.path,
    ) {
        ViewedMeRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}