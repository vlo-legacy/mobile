package com.f19.search_hotline_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.searchHotlineDetail(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.SearchHotlineDetail.path) {
        SearchHotlineDetailRouter(
            navController = navController,
            snackbarViewModel=snackbarViewModel
        )
    }
}
