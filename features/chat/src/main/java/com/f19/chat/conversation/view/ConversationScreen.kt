package com.f19.chat.conversation.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import android.Manifest
import androidx.hilt.navigation.compose.hiltViewModel
import android.util.Log
import com.f19.chat.conversation.viewmodel.Conversation
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute

@Composable
fun ConversationScreen(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    val hasSmsPermission by viewModel.hasSmsPermission.collectAsState()
    var showPermissionDialog by remember { mutableStateOf<Boolean>(!hasSmsPermission) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissionStatus()
        showPermissionDialog = !isGranted
        if (isGranted) viewModel.loadConversations()
    }

    LaunchedEffect(hasSmsPermission) {
        if (hasSmsPermission) {
            viewModel.loadConversations()
        }
    }

    if (showPermissionDialog && !hasSmsPermission) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Yêu cầu quyền truy cập SMS") },
            text = { Text("Ứng dụng cần quyền đọc SMS để hiển thị danh sách hội thoại. Vui lòng cấp quyền để tiếp tục.") },
            confirmButton = {
                Button(onClick = { requestPermissionLauncher.launch(Manifest.permission.READ_SMS) }) {
                    Text("Cấp quyền")
                }
            },
            dismissButton = {
                Button(onClick = { showPermissionDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Nhắn tin",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            color = Color(0xFF2196F3)
        )

        if (!hasSmsPermission) {
            Text(
                text = "Vui lòng cấp quyền đọc SMS để xem danh sách hội thoại.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            val conversations by viewModel.conversations.collectAsState()
            val isLoading by viewModel.isLoading.collectAsState()
            val error by viewModel.error.collectAsState()

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null) {
                Text(
                    text = error!!,
                    modifier = Modifier.padding(16.dp),
                    color = Color.Red
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(conversations) { conversation ->
                        ConversationItem(
                            conversation = conversation,
                            onClick = {
                                val threadIdString = conversation.threadId.toString()
                                val route = "message/$threadIdString" // Sử dụng route trực tiếp thay vì home_route/message
                                Log.d("ConversationScreen", "Điều hướng đến tin nhắn với threadId: $threadIdString, route: $route")
                                try {
                                    navController.navigate(route) {
                                        // Pop lên HomeContainer nếu cần
                                        popUpTo(NavRoute.HomeRoute.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                } catch (e: IllegalArgumentException) {
                                    Log.e("ConversationScreen", "Lỗi điều hướng với route $route: ${e.message}")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConversationItem(
    conversation: Conversation,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(Color.LightGray, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = conversation.phoneNumber.take(2),
                color = Color.White,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = conversation.contactName ?: conversation.phoneNumber,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = conversation.lastMessage,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatTimestamp(conversation.timestamp),
                fontSize = 12.sp,
                color = Color.Gray
            )
            if (conversation.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(20.dp)
                        .background(Color.Green, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = conversation.unreadCount.toString(),
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return formatter.format(date)
}