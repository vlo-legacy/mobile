package com.f19.chat.message_star.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message_archive.view.MessageArchiveScreen
import com.f19.chat.message_archive.viewmodel.MessageArchiveViewModel
import com.f19.chat.message_star.view.MessageStarScreen
import com.f19.chat.message_star.viewmodel.MessageStarViewModel

@Composable
fun MessageStarRouter(
    navController: NavController,
    viewModel: MessageStarViewModel = hiltViewModel(),
) {
    MessageStarScreen(
        viewModel=viewModel,
        navController = navController
    )
}