package com.f19.search_business_tax_identification_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.searchBusinessTaxIdentificationDetail(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.SearchBusinessTaxIdentificationDetail.path) {
        SearchBusinessTaxIdentificationDetailRouter(
            navController = navController,
            snackbarViewModel=snackbarViewModel
        )
    }
} 