package com.f19.search_personal_tax_identification_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel

fun NavGraphBuilder.searchPersonalTaxIdentificationDetail(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.SearchPersonalTaxIdentificationDetail.withArgsFormat(Destination.SearchPersonalTaxIdentificationDetail.taxId),
        arguments = listOf(
            navArgument(Destination.SearchPersonalTaxIdentificationDetail.taxId) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(
            navDeepLink {
                uriPattern =
                    "vlo_app://${Destination.SearchPersonalTaxIdentificationDetail.path}/{${Destination.SearchPersonalTaxIdentificationDetail.taxId}}"
            }
        ),
    ) { backStackEntry ->
        val taxId =
            backStackEntry.arguments?.getString(Destination.SearchPersonalTaxIdentificationDetail.taxId)
                ?: ""
        SearchPersonalTaxIdentificationDetailRouter(
            navController = navController,
            snackbarViewModel = snackbarViewModel,
            taxId = taxId
        )
    }
} 