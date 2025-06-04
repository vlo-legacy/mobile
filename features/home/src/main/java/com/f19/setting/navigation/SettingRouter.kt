package com.f19.setting.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.account.ui.view.AccountScreen
import com.f19.account.ui.viewmodel.AccountScreenViewModel
import com.f19.setting.ui.view.SettingScreen
import com.f19.setting.ui.viewmodel.SettingScreenViewModel

@Composable
fun SettingRouter(
    navController: NavController,
    viewModel: SettingScreenViewModel = hiltViewModel(),
) {
    SettingScreen(
        viewModel = viewModel,
        navController = navController
    )
}