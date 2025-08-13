package com.f19.chat.message2.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.f19.common.constants.Destination

fun NavGraphBuilder.message2(
    navController: NavController,
) {
    composable(
        route = "message2/{threadId}?threadTitle={threadTitle}&threadText={threadText}&threadNumber={threadNumber}&searchedMessageId={searchedMessageId}&isRecycleBin={isRecycleBin}&isLaunchedFromShortcut={isLaunchedFromShortcut}",
        arguments = listOf(
            navArgument("threadId") {
                type = NavType.StringType
                nullable = false
            },
            navArgument("threadTitle") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("threadText") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("threadNumber") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("searchedMessageId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("isRecycleBin") {
                type = NavType.StringType
                nullable = true
                defaultValue = "false"
            },
            navArgument("isLaunchedFromShortcut") {
                type = NavType.StringType
                nullable = true
                defaultValue = "false"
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
        
        Message2Router(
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
