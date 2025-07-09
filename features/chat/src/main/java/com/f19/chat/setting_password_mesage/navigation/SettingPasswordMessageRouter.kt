package com.f19.chat.setting_password_mesage.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.create_password_mesage.view.CreatePasswordMessageScreen
import com.f19.chat.create_password_mesage.viewmodel.CreatePasswordMessageViewModel
import com.f19.chat.setting_password_mesage.view.SettingPasswordMessageScreen
import com.f19.chat.setting_password_mesage.viewmodel.SettingPasswordMessageViewModel

@Composable
fun SettingPasswordMessageRouter(
    navController: NavController,
    viewModel: SettingPasswordMessageViewModel = hiltViewModel(),
) {
    SettingPasswordMessageScreen(
        viewModel=viewModel,
        navController = navController
    )
}