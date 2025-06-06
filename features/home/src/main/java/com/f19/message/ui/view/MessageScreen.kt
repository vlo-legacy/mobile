package com.f19.message.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.f19.message.ui.viewmodel.MessageScreenViewModel

@Composable
fun MessageScreen(
    navController: NavController,
    viewModel: MessageScreenViewModel
) {
    val conversations = viewModel.conversations

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            items(conversations) { conversation ->
                Text(
                    text = "${conversation.contactName ?: conversation.phoneNumber}: ${conversation.lastMessage}",
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable(
                            onClick = {
                                viewModel.loadConversation(conversation.phoneNumber)
                                navController.navigate("conversation/${conversation.phoneNumber}")
                            }
                        )
                )
            }
        }
    }
}