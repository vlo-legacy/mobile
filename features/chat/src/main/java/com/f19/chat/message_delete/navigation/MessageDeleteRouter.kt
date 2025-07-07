package com.f19.chat.message_delete.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message_archive.view.MessageArchiveScreen
import com.f19.chat.message_archive.viewmodel.MessageArchiveViewModel
import com.f19.chat.message_delete.view.MessageDeleteScreen
import com.f19.chat.message_delete.viewmodel.MessageDeleteViewModel

@Composable
fun MessageDeleteRouter(
    navController: NavController,
    viewModel: MessageDeleteViewModel = hiltViewModel(),
) {
    MessageDeleteScreen(
        viewModel=viewModel,
        navController = navController
    )
}