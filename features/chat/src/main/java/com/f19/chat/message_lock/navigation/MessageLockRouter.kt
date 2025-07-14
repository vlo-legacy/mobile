package com.f19.chat.message_lock.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message_delete.view.MessageDeleteScreen
import com.f19.chat.message_delete.viewmodel.MessageDeleteViewModel
import com.f19.chat.message_lock.view.MessageLockScreen
import com.f19.chat.message_lock.viewmodel.MessageLockViewModel

@Composable
fun MessageLockRouter(
    navController: NavController,
    viewModel: MessageLockViewModel = hiltViewModel(),
) {
    MessageLockScreen(
        viewModel=viewModel,
        navController = navController
    )
}