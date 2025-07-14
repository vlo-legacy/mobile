package com.f19.chat.create_message.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.create_message.view.CreateMessageScreen
import com.f19.chat.create_message.viewmodel.CreateMessageViewModel
import com.f19.chat.create_password_mesage.view.CreatePasswordMessageScreen
import com.f19.chat.create_password_mesage.viewmodel.CreatePasswordMessageViewModel

@Composable
fun CreateMessageRouter(
    navController: NavController,
    viewModel: CreateMessageViewModel = hiltViewModel(),
) {
    CreateMessageScreen(
        viewModel=viewModel,
        navController = navController
    )
}