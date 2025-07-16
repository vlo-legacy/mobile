package com.f19.general_setting.change_language.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.changeLanguage(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.ChangeLanguage.path,
    ) {
        ChangeLanguageRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}