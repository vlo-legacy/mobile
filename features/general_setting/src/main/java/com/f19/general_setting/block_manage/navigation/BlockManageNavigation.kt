package com.f19.general_setting.block_manage.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel


fun NavGraphBuilder.blockManage(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.BlockManage.path,
    ) {
        BlockManageRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel
        )
    }
}