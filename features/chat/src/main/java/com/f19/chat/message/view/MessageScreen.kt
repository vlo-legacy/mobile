package com.f19.chat.message.view

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message.viewmodel.Message
import com.f19.chat.message.viewmodel.MessageViewModel
import com.f19.chat.message.viewmodel.SimInfo
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(
    navController: NavController,
    threadId: String,
    viewModel: MessageViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nhắn tin",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                        color = Color(0xFF2196F3)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (navController.previousBackStackEntry != null) {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        content = { padding ->
            val threadIdLong = threadId.toLongOrNull() ?: 0L
            LaunchedEffect(threadIdLong) {
                if (threadIdLong != 0L) {
                    viewModel.loadMessages(threadIdLong)
                    viewModel.loadSimInfo()
                    viewModel.markMessagesAsRead(threadIdLong)
                } else {
                    navController.popBackStack()
                }
            }

            val hasSmsPermission by viewModel.hasSmsPermission.collectAsState()
            val hasSendSmsPermission by viewModel.hasSendSmsPermission.collectAsState()
            val hasPhoneStatePermission by viewModel.hasPhoneStatePermission.collectAsState()
            val simInfoList by viewModel.simInfoList.collectAsState()
            val selectedSim by viewModel.selectedSim.collectAsState()
            val messages by viewModel.messages.collectAsState()

            var showReadPermissionDialog by remember { mutableStateOf(!hasSmsPermission) }
            var showSendPermissionDialog by remember { mutableStateOf(false) }
            var showPhoneStatePermissionDialog by remember { mutableStateOf(!hasPhoneStatePermission) }
            var messageText by remember { mutableStateOf("") }

            val requestReadPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                viewModel.updatePermissionStatus()
                showReadPermissionDialog = !isGranted
                if (isGranted) viewModel.loadMessages(threadIdLong)
            }

            val requestSendPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                viewModel.updateSendPermissionStatus()
                showSendPermissionDialog = !isGranted
                if (isGranted && messageText.isNotBlank()) {
                    viewModel.sendMessage(threadIdLong, messageText)
                    messageText = ""
                }
            }

            val requestPhoneStatePermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                viewModel.updatePhoneStatePermissionStatus()
                showPhoneStatePermissionDialog = !isGranted
                if (isGranted) viewModel.loadSimInfo()
            }

            LaunchedEffect(hasSmsPermission) {
                if (hasSmsPermission) {
                    viewModel.loadMessages(threadIdLong)
                }
            }

            LaunchedEffect(hasPhoneStatePermission) {
                if (hasPhoneStatePermission) {
                    viewModel.loadSimInfo()
                }
            }

            if (showReadPermissionDialog && !hasSmsPermission) {
                AlertDialog(
                    onDismissRequest = { showReadPermissionDialog = false },
                    title = { Text("Yêu cầu quyền truy cập SMS") },
                    text = { Text("Ứng dụng cần quyền đọc SMS để hiển thị tin nhắn. Vui lòng cấp quyền để tiếp tục.") },
                    confirmButton = {
                        Button(onClick = { requestReadPermissionLauncher.launch(android.Manifest.permission.READ_SMS) }) {
                            Text("Cấp quyền")
                        }
                    },
                    dismissButton = {
                        Button(onClick = { showReadPermissionDialog = false }) {
                            Text("Hủy")
                        }
                    }
                )
            }

            if (showSendPermissionDialog && !hasSendSmsPermission) {
                AlertDialog(
                    onDismissRequest = { showSendPermissionDialog = false },
                    title = { Text("Yêu cầu quyền gửi SMS") },
                    text = { Text("Ứng dụng cần quyền gửi SMS để gửi tin nhắn. Vui lòng cấp quyền để tiếp tục.") },
                    confirmButton = {
                        Button(onClick = { requestSendPermissionLauncher.launch(android.Manifest.permission.SEND_SMS) }) {
                            Text("Cấp quyền")
                        }
                    },
                    dismissButton = {
                        Button(onClick = { showSendPermissionDialog = false }) {
                            Text("Hủy")
                        }
                    }
                )
            }

            if (showPhoneStatePermissionDialog && !hasPhoneStatePermission) {
                AlertDialog(
                    onDismissRequest = { showPhoneStatePermissionDialog = false },
                    title = { Text("Yêu cầu quyền truy cập thông tin SIM") },
                    text = { Text("Ứng dụng cần quyền đọc thông tin SIM để chọn SIM gửi tin nhắn. Vui lòng cấp quyền để tiếp tục.") },
                    confirmButton = {
                        Button(onClick = { requestPhoneStatePermissionLauncher.launch(android.Manifest.permission.READ_PHONE_STATE) }) {
                            Text("Cấp quyền")
                        }
                    },
                    dismissButton = {
                        Button(onClick = { showPhoneStatePermissionDialog = false }) {
                            Text("Hủy")
                        }
                    }
                )
            }

            val sheetState = rememberModalBottomSheetState()
            val scope = rememberCoroutineScope()
            val listState = rememberLazyListState()

            LaunchedEffect(messages, messageText) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.size - 1)
                }
            }

            LoadingOverlay(isLoading = viewModel.isLoading.collectAsState().value, title = "Loading ...") {
                var showSheet by remember { mutableStateOf(false) }

                if (showSheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showSheet = false },
                        sheetState = sheetState,
                        containerColor = Color.White,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Chọn SIM",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            simInfoList.forEach { sim ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectSim(sim)
                                            showSheet = false
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sim.displayName,
                                        style = TextStyle(fontSize = 16.sp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (sim == selectedSim) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.check),
                                            contentDescription = "Đã chọn",
                                            tint = Color(0xFF24A85D),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .imePadding()
                ) {
                    val error by viewModel.error.collectAsState()

                    if (error != null) {
                        Text(
                            text = error!!,
                            modifier = Modifier.padding(16.dp),
                            color = Color.Red
                        )
                    } else {
                        LazyColumn(
                            state = listState,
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

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clickable {
                                    if (hasPhoneStatePermission) {
                                        showSheet = true
                                    } else {
                                        showPhoneStatePermissionDialog = true
                                    }
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedSim?.displayName ?: "Chọn SIM",
                                style = TextStyle(fontSize = 16.sp, color = Color.Black)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Chọn SIM",
                                tint = Color.Black
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                color = Color.Black
                            ),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (messageText.isEmpty()) {
                                        Text(
                                            text = "Nhập tin nhắn...",
                                            color = Color.Gray,
                                            fontSize = 16.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (messageText.isNotBlank()) {
                                    if (hasSendSmsPermission) {
                                        viewModel.sendMessage(threadIdLong, messageText)
                                        messageText = ""
                                    } else {
                                        showSendPermissionDialog = true
                                    }
                                }
                            },
                            enabled = messageText.isNotBlank() && selectedSim != null
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Gửi",
                                tint = if (messageText.isNotBlank() && selectedSim != null) Color(0xFF2196F3) else Color.Gray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(DeviceUtils.navigationBarHeight() + 20.dp))
                }
            }
        }
    )
}

@Composable
fun MessageItem(message: Message) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start
    ) {
        val backgroundColor = if (message.isSent) Color(0xFFDCF8C6) else Color(0xFFF4F4F4)
        val bubbleShape = if (message.isSent) {
            RoundedCornerShape(topStart = 20.dp, topEnd = 0.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
        } else {
            RoundedCornerShape(topStart = 0.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(0.64f)
                .background(
                    color = backgroundColor,
                    shape = bubbleShape
                )
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = message.text,
                    fontSize = 16.sp,
                    color = if (message.isRead) Color.Black else Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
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