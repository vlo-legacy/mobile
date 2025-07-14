package com.f19.chat.conversation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.conversation(
    navController: NavController,
) {
    composable(route = Destination.Conversation.path) {
        ConversationRouter(
            navController,
        )
    }
}