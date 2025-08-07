package com.f19.chat.list_message_spam.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.common.constants.Destination

fun NavGraphBuilder.listMessageSpam(
    navController: NavController,
) {
    composable(route = Destination.ListMessageSpam.path) {
        ListMessageSpamRouter(
            navController,
        )
    }
} 