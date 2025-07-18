package com.f19.chat.search_message.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.f19.chat.search_message.view.SearchMessageScreen
import com.f19.common.constants.Destination

fun NavGraphBuilder.searchMessage(
    navController: NavController,
) {
    composable(route = Destination.SearchMessage.path) {
        SearchMessageScreen(
            navController,
        )
    }
}