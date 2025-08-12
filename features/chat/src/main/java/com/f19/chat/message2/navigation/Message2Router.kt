package com.f19.chat.message2.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.f19.chat.message2.view.Message2Screen

@Composable
fun Message2Router(
    navController: NavController,
    threadId: String,
    threadTitle: String? = null,
    threadText: String? = null,
    threadNumber: String? = null,
    searchedMessageId: Long? = null,
    isRecycleBin: Boolean = false,
    isLaunchedFromShortcut: Boolean = false
) {
    Message2Screen(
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
