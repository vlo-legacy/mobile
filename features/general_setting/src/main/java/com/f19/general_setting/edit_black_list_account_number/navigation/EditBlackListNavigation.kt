package com.f19.general_setting.edit_black_list_account_number.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.general_setting.detail_black_list_account_number.navigation.DetailBlackListRouter


fun NavGraphBuilder.editBlackListAccountNumber(
    navController: NavController,
//    snackbarViewModel: AppSnackbarViewModel,
) {
    composable(
        route = Destination.DetailBlackList.withArgsFormat(
            Destination.EditBlackList.id,
            Destination.EditBlackList.bankCode,
            Destination.EditBlackList.accountName,
            Destination.EditBlackList.accountNumber,
        ),
        arguments = listOf(
            navArgument(Destination.EditBlackList.id) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.EditBlackList.bankCode) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.EditBlackList.accountName) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.EditBlackList.accountNumber) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "truecaller://${Destination.EditBlackList.path}/{${Destination.EditBlackList.id}}/{${Destination.EditBlackList.bankCode}}/{${Destination.EditBlackList.accountName}}/{${Destination.EditBlackList.accountNumber}}"
        })
    ) {
        val id = it.arguments?.getString(Destination.EditBlackList.id) ?: ""
        val bankCode = it.arguments?.getString(Destination.EditBlackList.bankCode) ?: ""
        val accountName = it.arguments?.getString(Destination.EditBlackList.accountName) ?: ""
        val accountNumber = it.arguments?.getString(Destination.EditBlackList.accountNumber) ?: ""
        EditBlackListRouter(
            navController = navController,
            id = id,
            bankCode = bankCode,
            accountName = accountName,
            accountNumber = accountNumber,
        )
    }
}
