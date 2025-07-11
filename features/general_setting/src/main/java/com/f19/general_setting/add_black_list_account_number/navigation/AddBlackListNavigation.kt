package com.f19.general_setting.add_black_list_account_number.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.addBlackListAccountNumber(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.AddBlackList.path,
    ) {
        AddBlackListRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}