package com.f19.chat.list_message_spam.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.f19.chat.list_message_spam.view.ListMessageSpamScreen

@Composable
fun ListMessageSpamRouter(navController: NavController) {
    ListMessageSpamScreen(navController = navController)
} 