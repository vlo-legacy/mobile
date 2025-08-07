package com.f19.chat.enter_password_mesage.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.enter_password_mesage.view.EnterPasswordMessageScreen
import com.f19.chat.conversation.viewmodel.ConversationViewModel

@Composable
fun EnterPasswordMessageRouter(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    EnterPasswordMessageScreen(
        viewModel = viewModel,
        navController = navController
    )
}