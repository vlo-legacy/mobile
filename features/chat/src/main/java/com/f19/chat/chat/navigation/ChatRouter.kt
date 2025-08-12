package com.f19.chat.chat.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.f19.chat.chat.view.ChatScreen

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun ChatRouter(
    navController: NavController,
    threadId: String,
    threadTitle: String? = null,
    threadText: String? = null,
    threadNumber: String? = null,
    searchedMessageId: Long? = null,
    isRecycleBin: Boolean = false,
    isLaunchedFromShortcut: Boolean = false
) {
    ChatScreen(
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