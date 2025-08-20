package com.f19.search_business_tax_identification_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.searchBusinessTaxIdentificationDetail(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.SearchBusinessTaxIdentificationDetail.withArgsFormat(Destination.SearchBusinessTaxIdentificationDetail.taxId),
        arguments = listOf(
            navArgument(Destination.SearchBusinessTaxIdentificationDetail.taxId) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "vlo_app://${Destination.SearchBusinessTaxIdentificationDetail.path}/{${Destination.SearchBusinessTaxIdentificationDetail.taxId}}"
            }
        ),
    ) {backStackEntry ->
        val taxId =
            backStackEntry.arguments?.getString(Destination.SearchBusinessTaxIdentificationDetail.taxId)
                ?: ""
        SearchBusinessTaxIdentificationDetailRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel,
            taxId = taxId
        )
    }
} 