package com.f19.search_personal_tax_identification_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.searchPersonalTaxIdentificationDetail(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.SearchPersonalTaxIdentificationDetail.path) {
        SearchPersonalTaxIdentificationDetailRouter(
            navController = navController,
            snackbarViewModel=snackbarViewModel
        )
    }
} 