package com.f19.general_setting.detail_black_list_account_number.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.black_list_account_number.ui.view.DetailBlackListScreen

@Composable
fun DetailBlackListRouter(
    navController: NavController,
) {
    DetailBlackListScreen(
        navController = navController,
        viewModel = hiltViewModel()
    )
}