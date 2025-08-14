package com.f19.search_phone_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.searchPhoneDetail(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.SearchPhoneDetail.path) {
        SearchPhoneDetailRouter(
            navController = navController,
            snackbarViewModel=snackbarViewModel
        )
    }
} 