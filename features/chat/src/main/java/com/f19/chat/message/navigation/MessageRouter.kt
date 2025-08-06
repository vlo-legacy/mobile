package com.f19.chat.message.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message.view.MessageScreen
import com.f19.chat.message.viewmodel.MessageViewModel

@Composable
fun MessageRouter(
    navController: NavController,
    threadId: String,
    viewModel: MessageViewModel = hiltViewModel(),
    isFromDeepLink: Boolean = false,
    isFromNotification: Boolean = false,
) {
    MessageScreen(
        viewModel = viewModel,
        navController = navController,
        threadId = threadId,
        isFromDeepLink = isFromDeepLink,
        isFromNotification = isFromNotification
    )
}