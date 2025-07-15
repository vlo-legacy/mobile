package com.f19.general_setting.detail_black_list_account_number.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import java.net.URLDecoder
import java.net.URLEncoder

fun NavGraphBuilder.detailBlackListAccountNumber(
    navController: NavController,
) {
    composable(
        route = Destination.DetailBlackList.withArgsFormat(
            Destination.DetailBlackList.id,
            Destination.DetailBlackList.bankName,
            Destination.DetailBlackList.countryName,
            Destination.DetailBlackList.accountName,
            Destination.DetailBlackList.accountNumber,
            Destination.DetailBlackList.bankCode,
            Destination.DetailBlackList.bankImageUrl,
        ),
        arguments = listOf(
            navArgument(Destination.DetailBlackList.id) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.DetailBlackList.bankName) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.DetailBlackList.countryName) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.DetailBlackList.accountName) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.DetailBlackList.accountNumber) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.DetailBlackList.bankCode) {
                type = NavType.StringType
                nullable = false
            },
            navArgument(Destination.DetailBlackList.bankImageUrl) {
                type = NavType.StringType
                nullable = false
            }
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "truecaller://${Destination.DetailBlackList.path}/{${Destination.DetailBlackList.id}}/{${Destination.DetailBlackList.bankName}}/{${Destination.DetailBlackList.countryName}}/{${Destination.DetailBlackList.accountName}}/{${Destination.DetailBlackList.accountNumber}}/{${Destination.DetailBlackList.bankCode}}/{${Destination.DetailBlackList.bankImageUrl}}"
        })
    ) {
        val id = it.arguments?.getString(Destination.DetailBlackList.id) ?: ""
        val bankName = it.arguments?.getString(Destination.DetailBlackList.bankName) ?: ""
        val countryName = it.arguments?.getString(Destination.DetailBlackList.countryName) ?: ""
        val accountName = it.arguments?.getString(Destination.DetailBlackList.accountName) ?: ""
        val accountNumber = it.arguments?.getString(Destination.DetailBlackList.accountNumber) ?: ""
        val bankCode = it.arguments?.getString(Destination.DetailBlackList.bankCode) ?: ""
        val bankImageUrl = it.arguments?.getString(Destination.DetailBlackList.bankImageUrl)?:""

        DetailBlackListRouter(
            navController = navController,
            id = id,
            bankName = bankName,
            countryName = countryName,
            accountName = accountName,
            accountNumber = accountNumber,
            bankCode = bankCode,
            bankImageUrl = bankImageUrl,
        )
    }
}
