package com.f19.general_setting.setting.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel


fun NavGraphBuilder.generalSetting(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.GeneralSetting.path,
    ) {
        GeneralSettingRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}