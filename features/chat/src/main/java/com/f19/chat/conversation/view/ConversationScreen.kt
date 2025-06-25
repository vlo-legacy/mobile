package com.f19.chat.conversation.view

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.provider.Telephony
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.conversation.viewmodel.Conversation
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.resource.R
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ConversationScreen(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    val hasSmsPermission by viewModel.hasSmsPermission.collectAsState()
    var showPermissionDialog by remember { mutableStateOf(!hasSmsPermission) }
    val context = LocalContext.current

    // Launcher cho yêu cầu quyền
    val requestPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        android.util.Log.d("ConversationScreen", "Permissions result: $permissions")
        viewModel.updatePermissionStatus()
        showPermissionDialog = !permissions.all { it.value }
        if (permissions.all { it.value }) viewModel.loadConversations()
    }

    // Launcher cho yêu cầu SMS mặc định
    val smsRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val isDefault = result.resultCode == Activity.RESULT_OK
        android.util.Log.d("ConversationScreen", "SMS default status: $isDefault")
    }

    // Launcher cho yêu cầu thông báo
    val notificationSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    // Launcher cho yêu cầu tối ưu hóa pin
    val batteryOptimizationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    LaunchedEffect(hasSmsPermission) {
        if (!hasSmsPermission) {
            android.util.Log.d("ConversationScreen", "Requesting permissions")
            requestPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.RECEIVE_MMS,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            )
        } else {
            android.util.Log.d("ConversationScreen", "Permissions granted, loading conversations")
            viewModel.loadConversations()
        }
    }

    if (showPermissionDialog && !hasSmsPermission) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Yêu cầu quyền truy cập") },
            text = { Text("Ứng dụng cần quyền đọc và nhận SMS/MMS để hiển thị tin nhắn. Vui lòng cấp quyền để tiếp tục.") },
            confirmButton = {
                Button(onClick = {
                    requestPermissionsLauncher.launch(
                        arrayOf(
                            Manifest.permission.READ_SMS,
                            Manifest.permission.RECEIVE_SMS,
                            Manifest.permission.SEND_SMS,
                            Manifest.permission.RECEIVE_MMS,
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    )
                }) {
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

    Scaffold (
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* ... */ },
                shape = CircleShape,
                containerColor = Color(0xff24A85D),
                modifier = Modifier.size(51.dp),
                elevation = FloatingActionButtonDefaults.elevation()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_pencil),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 26.dp, height = 22.dp)
                )
            }
        }
    ){ paddingValues ->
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
                    .horizontalScroll(rememberScrollState())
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
                            selectedContainerColor = Color(0xFF24A85D),
                            containerColor = Color(0xFFE0E0E0),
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
            } else if (hasSmsPermission && !isDefaultSmsApp(context)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Không có quyền SMS mặc định. Một số tính năng có thể bị hạn chế.",
                        color = Color.Red,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Button(
                        onClick = {
                            requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                                android.util.Log.d("ConversationScreen", "SMS default request result: $granted")
                            }
                        }
                    ) {
                        Text("Đặt làm ứng dụng SMS mặc định")
                    }
                    Button(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            notificationSettingsLauncher.launch(intent)
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("Cài đặt thông báo")
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                                intent.data = Uri.parse("package:${context.packageName}")
                                batteryOptimizationLauncher.launch(intent)
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Tắt tối ưu hóa pin")
                        }
                    }
                }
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
            modifier = Modifier.size(50.dp)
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
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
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
                color = if (conversation.unreadCount > 0) Color.Black else Color.Black
            )
            Text(
                text = conversation.lastMessage,
                fontSize = 14.sp,
                color = if (conversation.unreadCount > 0) Color.Black else Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatTimestamp(conversation.timestamp),
                fontSize = 12.sp,
                color = if (conversation.unreadCount > 0) Color.Black else Color.Gray
            )
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val currentDate = Calendar.getInstance().time
    val messageDate = Date(timestamp)
    val calendar = Calendar.getInstance().apply { time = messageDate }
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val yesterday = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val oneWeekAgo = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -7)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    return when {
        calendar.timeInMillis >= today.timeInMillis -> {
            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
            formatter.format(messageDate)
        }
        calendar.timeInMillis >= yesterday.timeInMillis -> "Hôm qua"
        calendar.timeInMillis >= oneWeekAgo.timeInMillis -> {
            val dayOfWeek = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "Th 2"
                Calendar.TUESDAY -> "Th 3"
                Calendar.WEDNESDAY -> "Th 4"
                Calendar.THURSDAY -> "Th 5"
                Calendar.FRIDAY -> "Th 6"
                Calendar.SATURDAY -> "Th 7"
                Calendar.SUNDAY -> "CN"
                else -> ""
            }
            dayOfWeek
        }
        else -> {
            val formatter = SimpleDateFormat("dd 'thg' M", Locale.getDefault())
            formatter.format(messageDate)
        }
    }
}

fun isDefaultSmsApp(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)!!
        roleManager.isRoleHeld(RoleManager.ROLE_SMS)
    } else {
        val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
        defaultSmsPackage == context.packageName
    }
}

fun requestNotificationSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
        intent.putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, "message_channel")
        context.startActivity(intent)
    }
}

enum class Seg {
    INBOX, UNREAD, OTP, BLOCKED
}