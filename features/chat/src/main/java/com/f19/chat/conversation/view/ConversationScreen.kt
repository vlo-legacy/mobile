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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.f19.chat.conversation.viewmodel.Conversation
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.constants.Destination
import com.f19.common.constants.NavRoute
import com.f19.resource.R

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

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFFFFFF))
                .padding(paddingValues)
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Row cho các tab (FilterChip) với scroll ngang
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .horizontalScroll(rememberScrollState()) // Cho phép scroll ngang
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                listOf(
                    Seg.INBOX to "Hộp thư đến",
                    Seg.UNREAD to "Chưa đọc",
                    Seg.OTP to "OTP",
                    Seg.BLOCKED to "Chặn"
                ).forEach { (seg, label) ->
                    val isSelected = seg == viewModel.selectedSeg.value
                    val conversationCount = when (seg) {
                        Seg.INBOX -> viewModel.conversations.value.size
                        Seg.UNREAD -> viewModel.conversations.value.count { it.unreadCount > 0 }
                        Seg.OTP -> viewModel.conversations.value.count { it.lastMessage.contains("OTP", ignoreCase = true) }
                        Seg.BLOCKED -> viewModel.conversations.value.count { it.isBlocked }
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onSegmentChange(seg) },
                        label = {
                            Text(
                                text = "$label ($conversationCount)",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight(400),
                                    color = if (isSelected) Color(0xffffffff) else Color(0xff24A85D),
                                    letterSpacing = 0.25.sp,
                                )
                            )
                        },
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color.Transparent else Color(0xFF24A85D)
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF24A85D), // Màu xanh khi chọn
                            containerColor = Color(0xFFE0E0E0), // Màu xám khi chưa chọn
                            disabledContainerColor = Color.Transparent,
                        )
                    )
                }
            }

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
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp) // Thêm khoảng cách giữa các item
                    ) {
                        items(conversations) { conversation ->
                            ConversationItem(
                                conversation = conversation,
                                onClick = {
                                    val threadIdString = conversation.threadId.toString()
                                    val route = "message/$threadIdString"
                                    navController.navigate(route)
                                }
                            )
                        }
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(50.dp) // Kích thước avatar
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.LightGray, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = conversation.phoneNumber.take(2),
                    color = Color.White,
                    fontSize = 20.sp
                )
            }

            // Badge (chỉ hiển thị khi có tin nhắn chưa đọc)
            if (conversation.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd) // Căn góc trên bên phải
                        .offset(x = 4.dp, y = (-4).dp) // Điều chỉnh vị trí chồng lên ngoài góc
                        .background(Color(0xFF4CAF50), shape = CircleShape),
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

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = conversation.contactName ?: conversation.phoneNumber,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (conversation.unreadCount > 0) Color.White else Color.Black
            )
            Text(
                text = conversation.lastMessage,
                fontSize = 14.sp,
                color = if (conversation.unreadCount > 0) Color.Green else Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatTimestamp(conversation.timestamp),
                fontSize = 12.sp,
                color = if (conversation.unreadCount > 0) Color.White else Color.Gray
            )
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val currentDate = java.util.Calendar.getInstance().time
    val messageDate = java.util.Date(timestamp)
    val calendar = java.util.Calendar.getInstance().apply { time = messageDate }
    val today = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val yesterday = java.util.Calendar.getInstance().apply {
        add(java.util.Calendar.DAY_OF_YEAR, -1)
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val oneWeekAgo = java.util.Calendar.getInstance().apply {
        add(java.util.Calendar.DAY_OF_YEAR, -7)
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }

    return when {
        calendar.timeInMillis >= today.timeInMillis -> {
            val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            formatter.format(messageDate)
        }
        calendar.timeInMillis >= yesterday.timeInMillis -> "Hôm qua"
        calendar.timeInMillis >= oneWeekAgo.timeInMillis -> {
            val dayOfWeek = when (calendar.get(java.util.Calendar.DAY_OF_WEEK)) {
                java.util.Calendar.MONDAY -> "Th 2"
                java.util.Calendar.TUESDAY -> "Th 3"
                java.util.Calendar.WEDNESDAY -> "Th 4"
                java.util.Calendar.THURSDAY -> "Th 5"
                java.util.Calendar.FRIDAY -> "Th 6"
                java.util.Calendar.SATURDAY -> "Th 7"
                java.util.Calendar.SUNDAY -> "CN"
                else -> ""
            }
            dayOfWeek
        }
        else -> {
            val formatter = java.text.SimpleDateFormat("dd 'thg' M", java.util.Locale.getDefault())
            formatter.format(messageDate)
        }
    }
}

// Enum để định nghĩa các segment (tab)
enum class Seg {
    INBOX, UNREAD, OTP, BLOCKED
}