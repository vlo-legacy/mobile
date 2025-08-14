package com.f19.search_bank_account_detail.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.contacts.navigation.ContactsRouter

fun NavGraphBuilder.searchBankAccountDetail(
    navController: NavController,
    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(route = Destination.SearchBankAccountDetail.path) {
        SearchBankAccountDetailRouter(
            navController = navController,
            snackbarViewModel=snackbarViewModel
        )
    }
} 