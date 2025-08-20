package com.f19.general_setting.contact_request_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination


fun NavGraphBuilder.contactRequestDetail(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.ContactRequestDetail.path,
    ) {
        ContactRequestDetailRouter(
            navController = navController,
//            snackbarViewModel = snackbarViewModel
        )
    }
}