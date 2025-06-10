package com.f19.chat.message.navigation

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute

fun NavGraphBuilder.message(
    navController: NavController,
) {
    composable(
        route = Destination.Message.path,
        arguments = listOf(
            navArgument(Destination.Message.threadId) {
                type = NavType.StringType
                nullable = false
            },
        ),
        deepLinks = listOf(navDeepLink {
            uriPattern = "message://${Destination.Message.path}/{${Destination.Message.threadId}}"
        })
    ) { backStackEntry ->
        val threadId = backStackEntry.arguments?.getString(Destination.Message.threadId) ?: ""
        if (threadId.isEmpty()) {
            Log.e("MessageNavigation", "ID luồng không hợp lệ, quay lại")
            navController.popBackStack()
            return@composable
        }

        Log.d("MessageNavigation", "Navigating to message screen with threadId: $threadId")
        MessageRouter(
            navController = navController,
            threadId = threadId
        )
    }
}
