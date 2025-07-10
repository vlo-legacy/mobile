package com.f19.general_setting.black_list_account_number.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.blackListAccountNumber(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.BlackList.path,
    ) {
        BlackListRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}