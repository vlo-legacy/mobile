package com.f19.message.navigation

import ConversationScreen
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.message.ui.view.ConversationListScreen
import com.f19.message.ui.view.MessageScreen
import com.f19.message.ui.viewmodel.MessageScreenViewModel

@Composable
fun MessageRouter(
    navController: NavController,
    viewModel: MessageScreenViewModel = hiltViewModel(),
) {
    ConversationListScreen(
        viewModel = viewModel,
        navController = navController
    )
}