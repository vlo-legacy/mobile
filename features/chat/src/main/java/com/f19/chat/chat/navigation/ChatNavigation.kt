package com.f19.chat.chat.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.f19.common.constants.Destination

@RequiresApi(Build.VERSION_CODES.Q)
fun NavGraphBuilder.chat(
    navController: NavController,
) {
    composable(
        route = "chat/{threadId}",
        arguments = listOf(
            navArgument("threadId") {
                type = NavType.StringType
                nullable = false
            },
            navArgument("threadTitle") {
                type = NavType.StringType
                nullable = true
            },
            navArgument("threadText") {
                type = NavType.StringType
                nullable = true
            },
            navArgument("threadNumber") {
                type = NavType.StringType
                nullable = true
            },
            navArgument("searchedMessageId") {
                type = NavType.StringType
                nullable = true
            },
            navArgument("isRecycleBin") {
                type = NavType.StringType
                nullable = true
            },
            navArgument("isLaunchedFromShortcut") {
                type = NavType.StringType
                nullable = true
            }
        )
    ) { backStackEntry ->
        val threadId = backStackEntry.arguments?.getString("threadId") ?: ""
        val threadTitle = backStackEntry.arguments?.getString("threadTitle")
        val threadText = backStackEntry.arguments?.getString("threadText")
        val threadNumber = backStackEntry.arguments?.getString("threadNumber")
        val searchedMessageId = backStackEntry.arguments?.getString("searchedMessageId")?.toLongOrNull()
        val isRecycleBin = backStackEntry.arguments?.getString("isRecycleBin")?.toBoolean() ?: false
        val isLaunchedFromShortcut = backStackEntry.arguments?.getString("isLaunchedFromShortcut")?.toBoolean() ?: false
        
        ChatRouter(
            navController = navController,
            threadId = threadId,
            threadTitle = threadTitle,
            threadText = threadText,
            threadNumber = threadNumber,
            searchedMessageId = searchedMessageId,
            isRecycleBin = isRecycleBin,
            isLaunchedFromShortcut = isLaunchedFromShortcut
        )
    }
}
