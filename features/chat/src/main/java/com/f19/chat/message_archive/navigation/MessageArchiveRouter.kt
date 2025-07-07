package com.f19.chat.message_archive.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message_archive.view.MessageArchiveScreen
import com.f19.chat.message_archive.viewmodel.MessageArchiveViewModel
import com.f19.chat.message_setting.view.MessageSettingScreen
import com.f19.chat.message_setting.viewmodel.MessageSettingViewModel

@Composable
fun MessageArchiveRouter(
    navController: NavController,
    viewModel: MessageArchiveViewModel = hiltViewModel(),
) {
    MessageArchiveScreen(
        viewModel=viewModel,
        navController = navController
    )
}