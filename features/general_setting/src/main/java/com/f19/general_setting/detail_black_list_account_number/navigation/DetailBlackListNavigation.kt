package com.f19.general_setting.detail_black_list_account_number.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.detailBlackListAccountNumber(
    navController: NavController,
) {
    composable(
        route = Destination.DetailBlackList.path,
    ) {
        DetailBlackListRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}