package com.f19.chat.conversation.navigation

import ConversationScreen
import ConversationViewModel
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@Composable
fun ConversationRouter(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel(),
) {
    ConversationScreen(
//        onContinue = { fullPhoneNumber ->
//            // Simulate verification logic (e.g., navigate to Home if phone number is valid)
//            navController.navigate(Destination.OtpCheck.path)
//        },
        viewModel=viewModel,
        navController = navController
    )
}