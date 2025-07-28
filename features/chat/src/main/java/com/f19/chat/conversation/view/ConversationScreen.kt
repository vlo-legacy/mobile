package com.f19.chat.conversation.view

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.conversation.data_class.ConversationData
import com.f19.chat.conversation.data_class.Seg
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.state.ConversationState
import com.f19.chat.conversation.view.widget.ConversationItem
import com.f19.chat.conversation.view.widget.LockedScreen
import com.f19.chat.conversation.view.widget.MultiSelectTopBar
import com.f19.chat.conversation.view.widget.isDefaultSmsApp
import com.f19.chat.conversation.viewmodel.ConversationSession
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.constants.Destination
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.designsystem.components.dilog.LDialog
import com.f19.resource.R
import fzPoppins

// Định nghĩa UIConstants ở cấp độ package
object UIConstants {
    val PrimaryColor = Color(0xFF24A85D)
    val SelectedChipColor = Color(0xFF6BC090)
    val UnselectedChipColor = Color(0xFFBEBEBE)
    val BackgroundColor = Color.White
    val IconTint = Color(0xFF333333)
    val ErrorColor = Color.Red
    val FabSize = 51.dp
    val IconSize = 20.dp
    val SmallIconSize = 16.dp
    val ChipSpacing = 3.dp
    val ChipPadding = 4.dp
    val TextPadding = 16.dp
    val ButtonPadding = 8.dp
    val DividerColor = Color(0x0A000000)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    navController: NavController,
    viewModel: ConversationViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(!state.hasSmsPermission) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    
    // State để track trạng thái SMS mặc định
    var isDefaultSms by remember { mutableStateOf(isDefaultSmsApp(context)) }

    // Launcher cho quyền và cài đặt
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        android.util.Log.d("ConversationScreen", "Kết quả quyền: $permissions")
        viewModel.onEvent(ConversationEvent.UpdatePermissionStatus)
        showPermissionDialog = !permissions.all { it.value }
        if (permissions.all { it.value }) viewModel.onEvent(ConversationEvent.LoadConversations)
    }

    val smsRoleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val isDefault = result.resultCode == Activity.RESULT_OK
        android.util.Log.d("ConversationScreen", "Trạng thái SMS mặc định: $isDefault")
        if (isDefault) {
            // Cập nhật state local ngay lập tức
            isDefaultSms = true
            android.util.Log.d("ConversationScreen", "Load tin nhắn")
            viewModel.onEvent(ConversationEvent.LoadConversations)
        }
    }

    // Xử lý điều hướng và quyền
    LaunchedEffect(state.isMessageLockEnabled, state.isAuthenticated, state.passcode, state.hasNavigatedToLockScreen) {
        if (state.isMessageLockEnabled && !state.isAuthenticated && !ConversationSession.isAuthenticatedInSession && !state.hasNavigatedToLockScreen) {
            viewModel.onEvent(
                if (state.passcode.isNullOrEmpty()) ConversationEvent.CreatePasswordMessage(navController)
                else ConversationEvent.EnterPassword(navController)
            )
        }
    }

    LaunchedEffect(state.navigateToSettingMore) {
        if (state.navigateToSettingMore) {
            navController.navigate(Destination.MessageSetting.path) { launchSingleTop = true }
            viewModel.onEvent(ConversationEvent.ResetNavigation)
        }
    }

    LaunchedEffect(state.hasSmsPermission) {
        if (!state.hasSmsPermission) {
            android.util.Log.d("ConversationScreen", "Yêu cầu quyền")
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.RECEIVE_MMS,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            )
        } else {
            android.util.Log.d("ConversationScreen", "Quyền đã được cấp, tải hội thoại")
            viewModel.onEvent(ConversationEvent.LoadConversations)
        }
    }

    // Dialog xác nhận xóa
    if (showDeleteConfirmationDialog) {
        LDialog(
            titleText = "Xác nhận xóa",
            descriptionText = "Bạn có chắc chắn muốn xóa ${state.selectedItems.size} cuộc trò chuyện đã chọn? Hành động này không thể hoàn tác.",
            confirmText = "Xác nhận",
            dismissText = "Hủy",
            onDismiss = {
                showDeleteConfirmationDialog = false
                android.util.Log.d("ConversationScreen", "Hủy xóa")
            },
            onConfirm = {
                viewModel.onEvent(ConversationEvent.DeleteSelectedConversations)
                showDeleteConfirmationDialog = false
                android.util.Log.d("ConversationScreen", "Xác nhận xóa ${state.selectedItems.size} cuộc trò chuyện")
            }
        )
    }

    // Giao diện chính
    if (!state.isMessageLockEnabled || state.isAuthenticated || ConversationSession.isAuthenticatedInSession) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.onEvent(ConversationEvent.CreateMessage(navController)) },
                    shape = CircleShape,
                    containerColor = UIConstants.PrimaryColor,
                    modifier = Modifier.size(UIConstants.FabSize),
                    elevation = FloatingActionButtonDefaults.elevation()

                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pencil),
                        contentDescription = null,
                        modifier = Modifier.size(width = 26.dp, height = 22.dp)
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(UIConstants.BackgroundColor)
            ) {
                if (state.selectionMode) {
                    MultiSelectTopBar(
                        state = state,
                        viewModel = viewModel,
                        onDeleteClick = { showDeleteConfirmationDialog = true },
                        onMarkAsReadClick = { viewModel.onEvent(ConversationEvent.MarkSelectedConversationsAsRead) }
                    )
                } else {
                    TopBar(
                        state = state,
                        viewModel = viewModel,
                        showFilterMenu = showFilterMenu,
                        onShowFilterMenu = { showFilterMenu = it },
                        navController = navController,
                        context = context,
                        smsRoleLauncher = smsRoleLauncher
                    )
                }

                when {
                    !state.hasSmsPermission -> {
                        Text(
                            text = "Vui lòng cấp quyền đọc SMS để xem danh sách hội thoại.",
                            fontFamily = fzPoppins,
                            modifier = Modifier.padding(UIConstants.TextPadding)
                        )
                    }
                    else -> {
                        // Hiển thị cảnh báo nhẹ nếu chưa là SMS mặc định
                        if (!isDefaultSms) {
                            DefaultSmsWarning(
                                context = context,
                                smsRoleLauncher = smsRoleLauncher
                            )
                        }
                        
                        ConversationList(
                            state = state,
                            navController = navController,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    } else {
        LockedScreen(viewModel, navController)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(
    state: ConversationState,
    viewModel: ConversationViewModel,
    showFilterMenu: Boolean,
    onShowFilterMenu: (Boolean) -> Unit,
    navController: NavController,
    context: Context,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            modifier = Modifier.fillMaxWidth(),
            title = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(UIConstants.ChipSpacing),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .horizontalScroll(rememberScrollState())
                        .background(Color.White, RoundedCornerShape(8.dp))
                ) {
                    val segments = listOf(
                        Seg.INBOX to "Hộp thư đến",
                        Seg.UNREAD to "Chưa đọc",
                        Seg.OTP to "OTP",
                        Seg.BLOCKED to "Chặn"
                    )
                    segments.forEach { (seg, label) ->
                        val isSelected = seg == state.selectedSeg
                        val conversationCount by remember(state.allConversations, state.selectedSeg) {
                            derivedStateOf {
                                when (seg) {
                                    Seg.INBOX -> state.allConversations.count { !it.isBlocked }
                                    Seg.UNREAD -> state.allConversations.count { it.unreadCount > 0 && !it.isBlocked }
                                    Seg.OTP -> state.allConversations.count {
                                        it.lastMessage.contains("OTP", ignoreCase = true) && !it.isBlocked
                                    }
                                    Seg.BLOCKED -> state.allConversations.count { it.isBlocked }
                                    else -> 0
                                }
                            }
                        }

                        FilterChip(
                            border = null,
                            selected = isSelected,
                            onClick = { viewModel.onEvent(ConversationEvent.SegmentChanged(seg)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = label,
                                        style = TextStyle(
                                            fontFamily = fzPoppins,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight(400),
                                            color = if (isSelected) Color.White else Color.Black
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isSelected) UIConstants.SelectedChipColor else UIConstants.UnselectedChipColor,
                                                shape = CircleShape
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = conversationCount.toString(),
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(50.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UIConstants.PrimaryColor,
                                containerColor = Color(0xFFEFEFEF)
                            ),
                            modifier = Modifier
                                .padding(vertical = UIConstants.ChipPadding)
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
            Box(
                modifier = Modifier
                    .size(25.dp)
                    .clickable {
                        viewModel.onEvent(ConversationEvent.MessageSearch(navController))
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = "Search",
                    modifier = Modifier.size(UIConstants.SmallIconSize),
                    tint = UIConstants.IconTint
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box {
                Box(
                    modifier = Modifier
                        .size(25.dp)
                        .clickable { onShowFilterMenu(true) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_setting),
                        contentDescription = "Settings",
                        modifier = Modifier.size(UIConstants.SmallIconSize),
                        tint = UIConstants.IconTint
                    )
                }
                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = { onShowFilterMenu(false) },
                    containerColor = Color.White
                ) {
                    FilterMenuItems(
                        onItemClick = { event ->
                            onShowFilterMenu(false)
                            if (event != null) viewModel.onEvent(event)
                            else requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                                android.util.Log.d("ConversationScreen", "SMS default request result: $granted")
                            }
                        },
                        navController = navController,
                        smsRoleLauncher = smsRoleLauncher,
                        context= LocalContext.current
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterMenuItems(
    onItemClick: (ConversationEvent?) -> Unit,
    navController: NavController,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>,
    context: Context
) {
    val menuItems = listOf(
        Triple("Danh sách chặn (sđt)", R.drawable.ic_spam, null),
        Triple("Xoá inbox", R.drawable.ic_mesage_inbox, ConversationEvent.MessageDelete(navController)),
        Triple("Tin nhắn đánh dấu sao", R.drawable.ic_mesage_star, ConversationEvent.MessageStar(navController)),
        Triple("Đổi app nhắn tin mặc định", R.drawable.ic_refresh_circle, null),
        Triple("Cuộc trò chuyện lưu trữ", R.drawable.ic_mesage_archive, ConversationEvent.MessageArchive(navController)),
        Triple("Cài đặt khóa trang nhắn tin", R.drawable.ic_lock_2, ConversationEvent.CreatePasswordMessage(navController)),
        Triple("Cài đặt thêm", R.drawable.ic_setting_2, ConversationEvent.SettingMore)
    )

    menuItems.forEach { (title, icon, event) ->
        DropdownMenuItem(
            text = {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = UIConstants.IconTint
                    )
                )
            },
            leadingIcon = {
                Image(
                    painter = painterResource(id = icon),
                    contentDescription = title,
                    modifier = Modifier
                        .size(width = 20.dp, height = 14.dp)
                        .clip(CircleShape)
                )
            },
            onClick = {
                if (title == "Đổi app nhắn tin mặc định") {
                    android.util.Log.d("ConversationScreen", "Đã nhấn 'Đổi app nhắn tin mặc định', mở hộp thoại chọn SMS mặc định")
                    requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                        android.util.Log.d("ConversationScreen", "Kết quả chọn SMS mặc định: $granted")
                    }
                } else {
                    onItemClick(event)
                }
            }
        )
    }
}

@Composable
private fun PermissionWarning(
    context: Context,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(UIConstants.TextPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Không có quyền SMS mặc định. Một số tính năng có thể bị hạn chế.",
            fontFamily = fzPoppins,
            color = UIConstants.ErrorColor,
            modifier = Modifier.padding(bottom = UIConstants.ButtonPadding)
        )
        Button(
            onClick = {
                requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                    android.util.Log.d("ConversationScreen", "SMS default request result: $granted")
                }
            }
        ) {
            Text("Đặt làm ứng dụng SMS mặc định", fontFamily = fzPoppins)
        }
    }
}

@Composable
private fun DefaultSmsWarning(
    context: Context,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3CD) // Màu vàng nhạt
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bell),
                    contentDescription = "Warning",
                    tint = Color(0xFF856404),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Để gửi tin nhắn, hãy đặt làm SMS mặc định",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF856404)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            
            TextButton(
                onClick = {
                    requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                        android.util.Log.d("ConversationScreen", "SMS default request result: $granted")
                    }
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = UIConstants.PrimaryColor
                )
            ) {
                Text(
                    text = "Cài đặt",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500)
                    )
                )
            }
        }
    }
}

@Composable
private fun ConversationList(
    state: ConversationState,
    navController: NavController,
    viewModel: ConversationViewModel
) {
    when {
        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        state.error != null -> {
            Text(
                text = state.error,
                modifier = Modifier.padding(UIConstants.TextPadding),
                color = UIConstants.ErrorColor
            )
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                items(state.conversations, key = { it.threadId }) { conversation ->
                    Column {
                        ConversationItem(
                            conversation = conversation,
                            onClick = {
                                if (!state.selectionMode) {
                                    navController.navigate("message/${conversation.threadId}")
                                } else {
                                    viewModel.onEvent(ConversationEvent.SelectItem(conversation.threadId))
                                }
                            },
                            onLongClick = {
                                viewModel.onEvent(ConversationEvent.ToggleSelectionMode)
                                viewModel.onEvent(ConversationEvent.SelectItem(conversation.threadId))
                            },
                            selectionMode = state.selectionMode,
                            isSelected = conversation.threadId in state.selectedItems
                        )
                        Divider(
                            color = UIConstants.DividerColor,
                            thickness = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }
                }
            }
        }
    }
}