package com.f19.block_phone_vlo.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.blockPhoneVlo(
    navController: NavController, snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.BlockPhoneVlo.path) {
        BlockPhoneVloRouter(
            navController = navController, snackbarViewModel = snackbarViewModel,
        )
    }
}