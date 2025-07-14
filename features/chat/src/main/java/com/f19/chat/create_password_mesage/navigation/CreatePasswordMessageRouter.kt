package com.f19.chat.create_password_mesage.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.create_password_mesage.view.CreatePasswordMessageScreen
import com.f19.chat.create_password_mesage.viewmodel.CreatePasswordMessageViewModel
import com.f19.chat.message_lock.view.MessageLockScreen
import com.f19.chat.message_lock.viewmodel.MessageLockViewModel

@Composable
fun CreatePasswordMessageRouter(
    navController: NavController,
    viewModel: CreatePasswordMessageViewModel = hiltViewModel(),
) {
    CreatePasswordMessageScreen(
        viewModel=viewModel,
        navController = navController
    )
}