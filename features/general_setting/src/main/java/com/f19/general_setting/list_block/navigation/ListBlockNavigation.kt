package com.f19.general_setting.list_block.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel


fun NavGraphBuilder.listBlock(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.ListBlock.path,
    ) {
        ListBlockRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel
        )
    }
}