package com.f19.chat.message_setting.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message_setting.view.MessageSettingScreen
import com.f19.chat.message_setting.viewmodel.MessageSettingViewModel

@Composable
fun MessageSettingRouter(
    navController: NavController,
    viewModel: MessageSettingViewModel = hiltViewModel(),
) {
    MessageSettingScreen(
        viewModel=viewModel,
        navController = navController
    )
}