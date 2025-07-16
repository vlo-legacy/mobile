package com.f19.general_setting.edit_black_list_account_number.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.add_black_list_account_number.ui.view.AddBlackListScreen
import com.f19.general_setting.edit_black_list_account_number.ui.view.EditBlackListScreen

@Composable
fun EditBlackListRouter(
    navController: NavController,
    id: String,
    bankCode: String,
    accountName: String,
    accountNumber: String,
) {
    EditBlackListScreen(
        navController = navController,
        viewModel = hiltViewModel(),
        id = id,
        bankCode = bankCode,
        accountName = accountName,
        accountNumber = accountNumber,
    )
}