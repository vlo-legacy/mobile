package com.f19.chat.list_message_spam.view

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.conversation.view.widget.ConversationItem
import com.f19.chat.list_message_spam.event.ListMessageSpamEvent
import com.f19.chat.list_message_spam.state.ListMessageSpamState
import com.f19.chat.list_message_spam.viewmodel.ListMessageSpamViewModel
import com.f19.chat.message.view.widget.BlockNumberDialog
import com.f19.common.BlockedNumbersManager
import com.f19.common.Events
import com.f19.common.utils.UIConstants
import com.f19.designsystem.components.dilog.LDialog
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListMessageSpamScreen(
    navController: NavController,
    viewModel: ListMessageSpamViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    var showUnblockNumbersDialog by remember { mutableStateOf(false) }

    // Launcher cho quyền
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        viewModel.onEvent(ListMessageSpamEvent.UpdatePermissionStatus)
        if (permissions.all { it.value }) {
            viewModel.onEvent(ListMessageSpamEvent.LoadBlockedConversations)
        }
    }

    // Load dữ liệu khi màn hình được tạo
    LaunchedEffect(Unit) {
        viewModel.onEvent(ListMessageSpamEvent.LoadBlockedConversations)
    }

    // Kiểm tra quyền
    LaunchedEffect(state.hasSmsPermission) {
        if (!state.hasSmsPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.RECEIVE_SMS
                )
            )
        }
    }

    // Dialog xác nhận xóa
    if (showDeleteConfirmationDialog) {
        LDialog(
            titleText = "Xác nhận xóa",
            descriptionText = if (state.selectionMode) {
                "Bạn có chắc chắn muốn xóa ${state.selectedItems.size} số đã chặn khỏi danh sách?"
            } else {
                "Bạn có chắc chắn muốn xóa tất cả ${state.blockedConversations.size} số đã chặn khỏi danh sách?"
            },
            confirmText = "Xác nhận",
            dismissText = "Hủy",
            onDismiss = { showDeleteConfirmationDialog = false },
            onConfirm = {
                if (state.selectionMode) {
                    viewModel.onEvent(ListMessageSpamEvent.DeleteSelectedConversations)
                } else {
                    viewModel.onEvent(ListMessageSpamEvent.DeleteAllBlockedNumbers)
                }
                showDeleteConfirmationDialog = false
            }
        )
    }

    // Dialog xác nhận bỏ chặn
    if (showUnblockNumbersDialog) {
        val phoneNumbersToUnblock = if (state.selectionMode) {
            state.selectedItems.toList()
        } else {
            state.blockedConversations.map { it.phoneNumber }
        }
        
        if (phoneNumbersToUnblock.isNotEmpty()) {
            val phoneNumbersText = phoneNumbersToUnblock.joinToString(", ")
            BlockNumberDialog(
                isBlocking = false,
                phoneNumber = phoneNumbersText,
                onDismiss = { showUnblockNumbersDialog = false },
                onConfirm = {
                    scope.launch {
                        var successCount = 0
                        phoneNumbersToUnblock.forEach { phoneNumber ->
                            val success = BlockedNumbersManager.removeBlockedNumber(context, phoneNumber)
                            if (success) successCount++
                        }
                        
                        if (successCount > 0) {
                            android.widget.Toast.makeText(
                                context,
                                "Đã bỏ chặn $successCount số điện thoại",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                            
                            // Gửi event để refresh conversation list
                            EventBus.getDefault().post(Events.RefreshConversations())
                            
                            // Reload danh sách
                            viewModel.onEvent(ListMessageSpamEvent.LoadBlockedConversations)
                            
                            // Exit selection mode nếu đang trong selection mode
                            if (state.selectionMode) {
                                viewModel.onEvent(ListMessageSpamEvent.ToggleSelectionMode)
                            }
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                "Lỗi khi bỏ chặn số điện thoại",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    showUnblockNumbersDialog = false
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Danh sách chặn",
                        fontFamily = fzPoppins,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = Color.Black
                        )
                    }
                },
                actions = {
                    Row {
                        if (state.selectionMode) {
                            // Nút xóa (chỉ hiển thị trong selection mode)
                            IconButton(
                                onClick = { 
                                    if (state.selectedItems.isNotEmpty()) {
                                        showDeleteConfirmationDialog = true
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_delete),
                                    contentDescription = "Xóa đã chọn",
                                    tint = Color.Black
                                )
                            }
                        } else {
                            // Nút bỏ chặn tất cả (chỉ hiển thị khi không trong selection mode)
                            IconButton(
                                onClick = { 
                                    if (state.blockedConversations.isNotEmpty()) {
                                        showUnblockNumbersDialog = true
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_spam),
                                    contentDescription = "Bỏ chặn tất cả",
                                    tint = Color.Black
                                )
                            }
                        }
                        
                        // Nút chọn tất cả/bỏ chọn tất cả
                        IconButton(
                            onClick = { 
                                if (state.selectionMode) {
                                    if (state.selectedItems.size == state.blockedConversations.size) {
                                        // Nếu đã chọn tất cả thì bỏ chọn tất cả
                                        viewModel.onEvent(ListMessageSpamEvent.DeselectAllItems)
                                    } else {
                                        // Nếu chưa chọn tất cả thì chọn tất cả
                                        viewModel.onEvent(ListMessageSpamEvent.SelectAllItems)
                                    }
                                } else {
                                    // Vào selection mode
                                    viewModel.onEvent(ListMessageSpamEvent.ToggleSelectionMode)
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = R.drawable.ic_select_all
                                ),
                                contentDescription = if (state.selectionMode && state.selectedItems.size == state.blockedConversations.size) {
                                    "Bỏ chọn tất cả"
                                } else {
                                    "Chọn tất cả"
                                },
                                tint = Color.Black
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(UIConstants.BackgroundColor)
        ) {
            when {
                !state.hasSmsPermission -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Vui lòng cấp quyền đọc SMS để xem danh sách chặn.",
                            fontFamily = fzPoppins,
                            modifier = Modifier.padding(UIConstants.TextPadding)
                        )
                    }
                }
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                state.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.error ?: "Lỗi không xác định",
                            fontFamily = fzPoppins,
                            modifier = Modifier.padding(UIConstants.TextPadding),
                            color = UIConstants.ErrorColor
                        )
                    }
                }
                state.blockedConversations.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_spam),
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Chưa có số nào bị chặn",
                                fontFamily = fzPoppins,
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(
                            items = state.blockedConversations,
                            key = { it.threadId }
                        ) { conversation ->
                            Column {
                                ConversationItem(
                                    conversation = conversation,
                                    onClick = {
                                        if (!state.selectionMode) {
                                            // Ấn vào item để bỏ chặn ngay lập tức
                                            scope.launch {
                                                val success = BlockedNumbersManager.removeBlockedNumber(context, conversation.phoneNumber)
                                                if (success) {
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        "Đã bỏ chặn ${conversation.contactName ?: conversation.phoneNumber}",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                    
                                                    // Gửi event để refresh conversation list
                                                    EventBus.getDefault().post(Events.RefreshConversations())
                                                    
                                                    // Reload danh sách
                                                    viewModel.onEvent(ListMessageSpamEvent.LoadBlockedConversations)
                                                } else {
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        "Lỗi khi bỏ chặn",
                                                        android.widget.Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        } else {
                                            viewModel.onEvent(ListMessageSpamEvent.SelectItem(conversation.threadId.toString()))
                                        }
                                    },
                                    onLongClick = {
                                        viewModel.onEvent(ListMessageSpamEvent.ToggleSelectionMode)
                                        viewModel.onEvent(ListMessageSpamEvent.SelectItem(conversation.threadId.toString()))
                                    },
                                    selectionMode = state.selectionMode,
                                    isSelected = conversation.threadId.toString() in state.selectedItems,
                                    modifier = Modifier.animateContentSize(
                                        animationSpec = tween(durationMillis = 300)
                                    )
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
    }
} 