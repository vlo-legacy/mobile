package com.f19.account.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.account.ui.view.AccountScreen
import com.f19.account.ui.viewmodel.AccountScreenViewModel

@Composable
fun AccountRouter(
    navController: NavController,
    viewModel: AccountScreenViewModel = hiltViewModel(),
) {
    AccountScreen(
        viewModel = viewModel,
        navController = navController
    )
}