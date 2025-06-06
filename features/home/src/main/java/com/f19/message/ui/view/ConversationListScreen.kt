package com.f19.message.ui.view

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
import com.f19.message.ui.viewmodel.MessageScreenViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.platform.LocalContext

@Composable
fun ConversationListScreen(
    navController: NavController,
    viewModel: MessageScreenViewModel
) {
    val hasSmsPermission by viewModel.hasSmsPermission
    var showPermissionDialog by remember { mutableStateOf(!hasSmsPermission) }

    // Launcher để yêu cầu quyền
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissionStatus()
        showPermissionDialog = false
    }

    // Tự động tải danh sách hội thoại khi có quyền
    LaunchedEffect(hasSmsPermission) {
        if (hasSmsPermission) {
            viewModel.loadConversations()
        }
    }

    // Hiển thị dialog yêu cầu quyền nếu chưa có
    if (showPermissionDialog && !hasSmsPermission) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Yêu cầu quyền truy cập SMS") },
            text = { Text("Ứng dụng cần quyền đọc SMS để hiển thị danh sách hội thoại. Vui lòng cấp quyền để tiếp tục.") },
            confirmButton = {
                Button(
                    onClick = {
                        requestPermissionLauncher.launch(Manifest.permission.READ_SMS)
                    }
                ) {
                    Text("Cấp quyền")
                }
            },
            dismissButton = {
                Button(
                    onClick = { showPermissionDialog = false }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Tiêu đề
        Text(
            text = "Nhắn tin",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            color = Color(0xFF2196F3) // Màu xanh giống trong hình
        )

        if (!hasSmsPermission) {
            Text(
                text = "Vui lòng cấp quyền đọc SMS để xem danh sách hội thoại.",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            val conversations by remember { derivedStateOf { viewModel.conversations } }
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(conversations) { conversation ->
                    ConversationItem(
                        conversation = conversation,
                        onClick = {
                            // Điều hướng đến màn hình chi tiết hội thoại
                            navController.navigate("conversation/${conversation.phoneNumber}")
                        }
                    )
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
        // Avatar (hình tròn)
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(Color.LightGray, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = conversation.phoneNumber.take(2), // Hiển thị 2 ký tự đầu của số điện thoại
                color = Color.White,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Nội dung hội thoại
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

        // Thời gian và số tin nhắn chưa đọc
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatTimestamp(conversation.timestamp), // Hàm định dạng thời gian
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

// Hàm định dạng thời gian (ví dụ: "9:41")
fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return formatter.format(date)
}