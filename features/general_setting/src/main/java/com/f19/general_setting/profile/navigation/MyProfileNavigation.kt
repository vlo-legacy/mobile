package com.f19.general_setting.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.myProfile(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.MyProfile.path,
    ) {
        MyProfileRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}