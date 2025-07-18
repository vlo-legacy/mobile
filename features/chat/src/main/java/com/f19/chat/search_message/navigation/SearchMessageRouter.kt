package com.f19.chat.search_message.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.f19.chat.create_message.view.CreateMessageScreen
import com.f19.chat.search_message.view.SearchMessageScreen

@Composable
fun SearchMessageRouter(
    navController: NavController,
) {
    SearchMessageScreen(
        navController = navController
    )
}