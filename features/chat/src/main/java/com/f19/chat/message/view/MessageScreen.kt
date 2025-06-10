package com.f19.chat.message.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message.viewmodel.Message
import com.f19.chat.message.viewmodel.MessageViewModel

@Composable
fun MessageScreen(
    navController: NavController,
    threadId: String,
    viewModel: MessageViewModel = hiltViewModel()
) {
    // Chuyển đổi threadId từ String sang Long
    val threadIdLong = threadId.toLongOrNull() ?: 0L
    LaunchedEffect(threadIdLong) {
        if (threadIdLong != 0L) {
            viewModel.loadMessages(threadIdLong)
        } else {
            // Ghi log hoặc xử lý lỗi nếu threadId không hợp lệ
            navController.popBackStack()
        }
    }

    val hasSmsPermission by viewModel.hasSmsPermission.collectAsState()
    var showPermissionDialog by remember { mutableStateOf<Boolean>(!hasSmsPermission) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updatePermissionStatus()
        showPermissionDialog = !isGranted
        if (isGranted) viewModel.loadMessages(threadIdLong)
    }

    LaunchedEffect(hasSmsPermission) {
        if (hasSmsPermission) {
            viewModel.loadMessages(threadIdLong)
        }
    }

    if (showPermissionDialog && !hasSmsPermission) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Yêu cầu quyền truy cập SMS") },
            text = { Text("Ứng dụng cần quyền đọc SMS để hiển thị tin nhắn. Vui lòng cấp quyền để tiếp tục.") },
            confirmButton = {
                Button(onClick = { requestPermissionLauncher.launch(android.Manifest.permission.READ_SMS) }) {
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Text(
                text = "Nhắn tin",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                modifier = Modifier.padding(start = 8.dp),
                color = Color(0xFF2196F3)
            )
        }

        val messages by viewModel.messages.collectAsState()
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
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    MessageItem(message = message)
                }
            }
        }
    }
}

@Composable
fun MessageItem(message: Message) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (message.isSent) Color(0xFFDCF8C6) else Color.LightGray,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(8.dp)
        ) {
            Column {
                Text(
                    text = message.text,
                    fontSize = 16.sp
                )
                Text(
                    text = formatTimestamp(message.timestamp),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return formatter.format(date)
}