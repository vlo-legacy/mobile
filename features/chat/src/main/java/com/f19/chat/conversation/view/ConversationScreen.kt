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
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.conversation.data_class.ConversationData
import com.f19.chat.conversation.data_class.Seg
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.state.ConversationState
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.resource.R
import fzPoppins
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(!state.hasSmsPermission) }
    var filterMenu by remember { mutableStateOf(false) }
    var filterCallMenu by remember { mutableStateOf(false) }
    var showPasscodeDialog by remember { mutableStateOf(state.isMessageLockEnabled && !state.isAuthenticated) }
    var passcodeInput by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf<String?>(null) }
    var showLockSettingDialog by remember { mutableStateOf(false) }
    var newPasscode by remember { mutableStateOf("") }
    var confirmPasscode by remember { mutableStateOf("") }
    var lockSettingError by remember { mutableStateOf<String?>(null) }

    // Launcher cho yêu cầu quyền
    val requestPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        android.util.Log.d("ConversationScreen", "Permissions result: $permissions")
        viewModel.onEvent(ConversationEvent.UpdatePermissionStatus)
        showPermissionDialog = !permissions.all { it.value }
        if (permissions.all { it.value }) viewModel.onEvent(ConversationEvent.LoadConversations)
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

    LaunchedEffect(state.hasSmsPermission) {
        if (!state.hasSmsPermission) {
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
            viewModel.onEvent(ConversationEvent.LoadConversations)
        }
    }

    // Dialog nhập mã khóa
    if (showPasscodeDialog && state.isMessageLockEnabled) {
        AlertDialog(
            onDismissRequest = { /* Không cho phép đóng dialog trừ khi xác thực */ },
            title = { Text("Nhập mã khóa") },
            text = {
                Column {
                    Text("Vui lòng nhập mã để xem tin nhắn.")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = passcodeInput,
                        onValueChange = { passcodeInput = it },
                        label = { Text("Mã") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = passcodeError != null,
                        supportingText = passcodeError?.let { { Text(it, color = Color.Red) } }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onEvent(ConversationEvent.VerifyPasscode(passcodeInput))
                        if (state.isAuthenticated) {
                            showPasscodeDialog = false
                            passcodeError = null
                            passcodeInput = ""
                        } else {
                            passcodeError = "Mã không đúng"
                        }
                    }
                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        // Thoát ứng dụng
                        (context as? Activity)?.finish()
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // Dialog cài đặt khóa
    if (showLockSettingDialog) {
        AlertDialog(
            onDismissRequest = { showLockSettingDialog = false },
            title = { Text("Cài đặt khóa màn hình tin nhắn") },
            text = {
                Column {
                    Text("Nhập mã mới (4-6 chữ số) hoặc tắt khóa.")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = newPasscode,
                        onValueChange = { newPasscode = it },
                        label = { Text("Mã mới") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = lockSettingError != null
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = confirmPasscode,
                        onValueChange = { confirmPasscode = it },
                        label = { Text("Xác nhận mã") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = lockSettingError != null,
                        supportingText = lockSettingError?.let { { Text(it, color = Color.Red) } }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.onEvent(ConversationEvent.DisableMessageLock)
                            showLockSettingDialog = false
                            newPasscode = ""
                            confirmPasscode = ""
                            lockSettingError = null
                        }
                    ) {
                        Text("Tắt khóa")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPasscode.length in 4..6 && newPasscode == confirmPasscode) {
                            viewModel.onEvent(ConversationEvent.EnableMessageLock(newPasscode))
                            showLockSettingDialog = false
                            newPasscode = ""
                            confirmPasscode = ""
                            lockSettingError = null
                        } else {
                            lockSettingError = if (newPasscode.length !in 4..6) {
                                "Mã phải có 4-6 chữ số"
                            } else {
                                "Mã xác nhận không khớp"
                            }
                        }
                    }
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showLockSettingDialog = false
                        newPasscode = ""
                        confirmPasscode = ""
                        lockSettingError = null
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // Chỉ hiển thị nội dung nếu đã xác thực hoặc khóa không bật
    if (!state.isMessageLockEnabled || state.isAuthenticated) {
        Scaffold(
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
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.White)
            ) {
                if (state.selectionMode) {
                    MultiSelectTopBar(state, viewModel)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        TopAppBar(
                            modifier = Modifier
                                .fillMaxWidth(),
                            title = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier
                                        .horizontalScroll(rememberScrollState())
                                        .background(Color(0xFFFFFFFF), RoundedCornerShape(8.dp))
                                ) {
                                    listOf(
                                        Seg.INBOX to "Hộp thư đến",
                                        Seg.UNREAD to "Chưa đọc",
                                        Seg.OTP to "OTP",
                                        Seg.BLOCKED to "Chặn"
                                    ).forEach { (seg, label) ->
                                        val isSelected = seg == state.selectedSeg
                                        val conversationCount = when (seg) {
                                            Seg.INBOX -> state.allConversations.count { !it.isBlocked }
                                            Seg.UNREAD -> state.allConversations.count { it.unreadCount > 0 && !it.isBlocked }
                                            Seg.OTP -> state.allConversations.count { it.lastMessage.contains("OTP", ignoreCase = true) && !it.isBlocked }
                                            Seg.BLOCKED -> state.allConversations.count { it.isBlocked }
                                            else -> 0
                                        }

                                        FilterChip(
                                            border = null,
                                            selected = isSelected,
                                            onClick = {
                                                viewModel.onEvent(ConversationEvent.SegmentChanged(seg))
                                            },
                                            label = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = label,
                                                        style = TextStyle(
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight(400),
                                                            color = if (isSelected) Color.White else Color.Black
                                                        )
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                color = if (isSelected) Color(0xFF6BC090) else Color(0xFFBEBEBE),
                                                                shape = CircleShape
                                                            )
                                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = conversationCount.toString(),
                                                            color = Color.White,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(50.dp),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFF24A85D),
                                                containerColor = Color(0xFFEFEFEF)
                                            ),
                                            modifier = Modifier
                                                .padding(vertical = 4.dp)
                                                .then(if (isSelected) Modifier.animateContentSize() else Modifier)
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                titleContentColor = Color.Black
                            )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 12.dp, end = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box {
                                IconButton(
                                    onClick = { /* TODO: Xử lý tìm kiếm */ },
                                    modifier = Modifier
                                        .size(20.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_search),
                                        contentDescription = "Search",
                                        modifier = Modifier
                                            .size(14.dp),
                                        tint = Color(0xFF333333)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Box {
                                IconButton(
                                    onClick = { filterMenu = true },
                                    modifier = Modifier
                                        .size(20.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_setting),
                                        contentDescription = "Settings",
                                        modifier = Modifier.size(14.dp),
                                        tint = Color(0xFF333333)
                                    )
                                }
                                DropdownMenu(
                                    containerColor = Color.White,
                                    expanded = filterMenu,
                                    onDismissRequest = { filterMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Danh sách chặn (sđt)",
                                                style = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF333333)
                                                )
                                            )
                                        },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_spam),
                                                contentDescription = "Blocked List",
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 14.dp)
                                                    .clip(CircleShape)
                                            )
                                        },
                                        onClick = {
                                            filterMenu = false
                                            // TODO: Xử lý hiển thị danh sách chặn
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Xoá inbox",
                                                style = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF333333)
                                                )
                                            )
                                        },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_mesage_inbox),
                                                contentDescription = "Delete Inbox",
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 14.dp)
                                                    .clip(CircleShape)
                                            )
                                        },
                                        onClick = {
                                            filterMenu = false
                                            // TODO: Xử lý xóa inbox
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Tin nhắn đánh dấu sao",
                                                style = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF333333)
                                                )
                                            )
                                        },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_mesage_star),
                                                contentDescription = "Starred Messages",
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 14.dp)
                                                    .clip(CircleShape)
                                            )
                                        },
                                        onClick = {
                                            filterMenu = false
                                            // TODO: Xử lý hiển thị tin nhắn đánh dấu sao
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Đổi app nhắn tin mặc định",
                                                style = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF333333)
                                                )
                                            )
                                        },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_refresh_circle),
                                                contentDescription = "Change Default SMS App",
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 14.dp)
                                                    .clip(CircleShape)
                                            )
                                        },
                                        onClick = {
                                            filterMenu = false
                                            requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                                                android.util.Log.d("ConversationScreen", "SMS default request result: $granted")
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Cuộc trò chuyện lưu trữ",
                                                style = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF333333)
                                                )
                                            )
                                        },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_mesage_archive),
                                                contentDescription = "Archived Conversations",
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 14.dp)
                                                    .clip(CircleShape)
                                            )
                                        },
                                        onClick = {
                                            filterMenu = false
                                            // TODO: Xử lý hiển thị cuộc trò chuyện lưu trữ
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Cài đặt khóa trang nhắn tin",
                                                style = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF333333)
                                                )
                                            )
                                        },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_lock_2),
                                                contentDescription = "Lock Settings",
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 14.dp)
                                                    .clip(CircleShape)
                                            )
                                        },
                                        onClick = {
                                            filterMenu = false
                                            showLockSettingDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Cài đặt thêm",
                                                style = TextStyle(
                                                    fontSize = 12.sp,
                                                    fontFamily = fzPoppins,
                                                    fontWeight = FontWeight(400),
                                                    color = Color(0xFF333333)
                                                )
                                            )
                                        },
                                        leadingIcon = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_setting_2),
                                                contentDescription = "Additional Settings",
                                                modifier = Modifier
                                                    .size(width = 20.dp, height = 14.dp)
                                                    .clip(CircleShape)
                                            )
                                        },
                                        onClick = {
                                            filterMenu = false
                                            // TODO: Xử lý cài đặt thêm
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                if (!state.hasSmsPermission) {
                    Text(
                        text = "Vui lòng cấp quyền đọc SMS để xem danh sách hội thoại.",
                        modifier = Modifier.padding(16.dp)
                    )
                } else if (state.hasSmsPermission && !isDefaultSmsApp(context)) {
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
                    val conversations = state.conversations
                    val isLoading = state.isLoading
                    val error = state.error
                    val selectionMode = state.selectionMode

                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (error != null) {
                        Text(
                            text = error,
                            modifier = Modifier.padding(16.dp),
                            color = Color.Red
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            items(conversations) { conversation ->
                                Column {
                                    ConversationItem(
                                        conversation = conversation,
                                        onClick = {
                                            if (!selectionMode) {
                                                val threadIdString = conversation.threadId.toString()
                                                val route = "message/$threadIdString"
                                                navController.navigate(route)
                                            } else {
                                                viewModel.onEvent(
                                                    ConversationEvent.SelectItem(
                                                        conversation.threadId
                                                    )
                                                )
                                            }
                                        },
                                        onLongClick = {
                                            viewModel.onEvent(ConversationEvent.ToggleSelectionMode)
                                            viewModel.onEvent(ConversationEvent.SelectItem(conversation.threadId))
                                        },
                                        selectionMode = selectionMode,
                                        isSelected = conversation.threadId in state.selectedItems
                                    )
                                    Divider(
                                        color = Color(0x0A000000),
                                        thickness = 1.dp,
                                        modifier = Modifier.fillMaxWidth()
                                            .padding(horizontal = 20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiSelectTopBar(
    state: ConversationState,
    viewModel: ConversationViewModel
) {
    val allSelected = state.selectedItems.size == state.conversations.size
    TopAppBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 10.dp),
        title = {
            Text(
                text = "${state.selectedItems.size} mục",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        },
        navigationIcon = {
            IconButton(onClick = {
                viewModel.onEvent(ConversationEvent.ToggleSelectionMode)
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete),
                    contentDescription = "Đóng",
                    tint = Color.Black
                )
            }
        },
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Icon mới clicked")
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_contacts),
                        contentDescription = "Mới",
                        tint = Color.Black
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Ẩn clicked")
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_message_notif),
                        contentDescription = "Ẩn",
                        tint = Color.Black
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Xóa clicked")
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_spam),
                        contentDescription = "Xóa",
                        tint = Color.Black
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Chuyển clicked")
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_remove),
                        contentDescription = "Chuyển",
                        tint = Color.Black
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        if (allSelected) {
                            viewModel.onEvent(ConversationEvent.DeselectAllItems)
                        } else {
                            viewModel.onEvent(ConversationEvent.SelectAllItems)
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(id = if (allSelected) R.drawable.ic_deselect else R.drawable.ic_select),
                        contentDescription = if (allSelected) "Bỏ chọn tất cả" else "Chọn tất cả",
                        tint = if (allSelected) Color.Black else Color(0xFF24A85D)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color.Black,
            navigationIconContentColor = Color.Black,
            actionIconContentColor = Color.Black
        )
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationItem(
    conversation: ConversationData,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    selectionMode: Boolean,
    isSelected: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .background(
                color = if (selectionMode && isSelected) Color(0xFFE7E6E6) else Color.Transparent
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(50.dp)
        ) {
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

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = conversation.contactName ?: conversation.phoneNumber,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight(600),
                    color = if (conversation.unreadCount > 0) Color(0xFF131313) else Color(0xFF131313)
                )
                Text(
                    text = formatTimestamp(conversation.timestamp),
                    fontSize = 12.sp,
                    color = if (conversation.unreadCount > 0) Color.Black else Color.Gray
                )
            }
            Text(
                text = conversation.lastMessage,
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight(400),
                color = if (conversation.unreadCount > 0) Color(0xFF131313) else Color(0xFF595959),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (selectionMode) {
            Image(
                painter = painterResource(id = if (isSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                contentDescription = null,
                modifier = Modifier
                    .size(17.dp)
                    .clickable { onClick() }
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