package com.f19.chat.conversation.view

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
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
import com.f19.chat.conversation.session.ConversationSession
import com.f19.chat.conversation.state.ConversationState
import com.f19.chat.conversation.view.widget.ConversationItem
import com.f19.chat.conversation.view.widget.LockedScreen
import com.f19.chat.conversation.view.widget.MultiSelectTopBar
import com.f19.chat.conversation.view.widget.TopBar
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.common.constants.Destination
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.common.utils.UIConstants
import com.f19.common.utils.isDefaultSmsApp
import com.f19.designsystem.components.dilog.LDialog
import com.f19.resource.R
import fzPoppins
import com.f19.chat.message.view.widget.BlockNumberDialog
import com.f19.common.BlockedNumbersManager
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.f19.chat.message2.navigation.Message2RouteHelper
import kotlinx.coroutines.CoroutineScope
import com.f19.common.Events
import org.greenrobot.eventbus.EventBus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    navController: NavController,
    viewModel: ConversationViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showFilterMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    var showBlockNumbersDialog by remember { mutableStateOf(false) }
    var showUnblockNumbersDialog by remember { mutableStateOf(false) }
    
    // State để track trạng thái SMS mặc định
    var isDefaultSms by remember { mutableStateOf(isDefaultSmsApp(context)) }

    // Launcher cho quyền và cài đặt
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        android.util.Log.d("ConversationScreen", "Kết quả quyền: $permissions")
        viewModel.onEvent(ConversationEvent.UpdatePermissionStatus)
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

    // Xử lý điều hướng và quyền - chỉ chạy khi app khởi động hoặc cần xác thực
    LaunchedEffect(state.isMessageLockEnabled, state.isAuthenticated, state.hasNavigatedToLockScreen) {
        // Refresh trạng thái từ repository khi quay về ConversationScreen
        if (ConversationSession.isAuthenticatedInSession && !state.isMessageLockEnabled) {
            viewModel.onEvent(ConversationEvent.RefreshPasswordStatus)
        }
        
        // Chỉ chuyển hướng khi thực sự cần thiết (app khởi động, chưa xác thực)
        if (state.isMessageLockEnabled && !state.isAuthenticated && !ConversationSession.isAuthenticatedInSession && !state.hasNavigatedToLockScreen) {
            // Kiểm tra passcode một cách đồng bộ
            viewModel.onEvent(ConversationEvent.CheckPasswordStatus(navController))
        }
    }
    // Routter đến cài đặt thêm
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
                        onMarkAsReadClick = { viewModel.onEvent(ConversationEvent.MarkSelectedConversationsAsRead) },
                        onBlockNumbers = { showBlockNumbersDialog = true },
                        onUnblockNumbers = { showUnblockNumbersDialog = true },
                        onPinConversations = { viewModel.onEvent(ConversationEvent.PinSelectedConversations) },
                        onUnpinConversations = { viewModel.onEvent(ConversationEvent.UnpinSelectedConversations) },
                        isInBlockedTab = state.selectedSeg == com.f19.chat.conversation.data_class.Seg.BLOCKED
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
                        SwipeableConversationContent(
                            state = state,
                            navController = navController,
                            viewModel = viewModel,
                            isDefaultSms = isDefaultSms,
                            smsRoleLauncher = smsRoleLauncher
                        )
                    }
                }
            }
        }
    } else {
        LockedScreen(viewModel, navController)
    }
    
    // Dialog xác nhận chặn số
    if (showBlockNumbersDialog) {
        val selectedPhoneNumbers = state.selectedItems.mapNotNull { threadId ->
            state.conversations.find { it.threadId == threadId }?.phoneNumber
        }.filter { it.isNotEmpty() }
        
        if (selectedPhoneNumbers.isNotEmpty()) {
            val phoneNumbersText = selectedPhoneNumbers.joinToString(", ")
            BlockNumberDialog(
                isBlocking = true,
                phoneNumber = phoneNumbersText,
                onDismiss = { showBlockNumbersDialog = false },
                onConfirm = {
                    scope.launch {
                        var successCount = 0
                        selectedPhoneNumbers.forEach { phoneNumber ->
                            val success = BlockedNumbersManager.addBlockedNumber(
                                context, 
                                phoneNumber, 
                                "Chặn từ ConversationScreen"
                            )
                            if (success) successCount++
                        }
                        
                        if (successCount > 0) {
                            android.widget.Toast.makeText(
                                context, 
                                "Đã chặn $successCount số điện thoại", 
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                            
                            // Gửi event để refresh conversation list ngay lập tức
                            EventBus.getDefault().post(Events.RefreshConversations())
                            
                            // Refresh conversation list
                            viewModel.onEvent(ConversationEvent.LoadConversations)
                            
                            // Exit selection mode
                            viewModel.onEvent(ConversationEvent.ToggleSelectionMode)
                        } else {
                            android.widget.Toast.makeText(
                                context, 
                                "Lỗi khi chặn số điện thoại", 
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    showBlockNumbersDialog = false
                }
            )
        }
    }
    
    // Dialog xác nhận bỏ chặn số
    if (showUnblockNumbersDialog) {
        val selectedPhoneNumbers = state.selectedItems.mapNotNull { threadId ->
            state.conversations.find { it.threadId == threadId }?.phoneNumber
        }.filter { it.isNotEmpty() }
        
        if (selectedPhoneNumbers.isNotEmpty()) {
            val phoneNumbersText = selectedPhoneNumbers.joinToString(", ")
            BlockNumberDialog(
                isBlocking = false,
                phoneNumber = phoneNumbersText,
                onDismiss = { showUnblockNumbersDialog = false },
                onConfirm = {
                    scope.launch {
                        var successCount = 0
                        selectedPhoneNumbers.forEach { phoneNumber ->
                            val success = BlockedNumbersManager.removeBlockedNumber(context, phoneNumber)
                            if (success) successCount++
                        }
                        
                        if (successCount > 0) {
                            android.widget.Toast.makeText(
                                context, 
                                "Đã bỏ chặn $successCount số điện thoại", 
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                            
                            // Gửi event để refresh conversation list ngay lập tức
                            EventBus.getDefault().post(Events.RefreshConversations())
                            
                            // Refresh conversation list
                            viewModel.onEvent(ConversationEvent.LoadConversations)
                            
                            // Exit selection mode
                            viewModel.onEvent(ConversationEvent.ToggleSelectionMode)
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
                    text = "Để thực hiện một số chức năng tin nhắn, hãy đặt làm SMS mặc định",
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
private fun SwipeableConversationContent(
    state: ConversationState,
    navController: NavController,
    viewModel: ConversationViewModel,
    isDefaultSms: Boolean,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    val scope = rememberCoroutineScope()
    val segments = listOf(Seg.INBOX, Seg.UNREAD, Seg.OTP, Seg.BLOCKED)
    val currentIndex = segments.indexOf(state.selectedSeg)
    
    // State để track drag offset
    var dragOffset by remember { mutableStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    
    // Threshold để trigger chuyển tab
    val threshold = 80f
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    dragOffset += delta
                },
                onDragStarted = { isDragging = true },
                onDragStopped = {
                    isDragging = false
                    when {
                        dragOffset > threshold && currentIndex > 0 -> {
                            // Vuốt sang phải -> chuyển tab trước
                            scope.launch {
                                viewModel.onEvent(ConversationEvent.SegmentChanged(segments[currentIndex - 1]))
                            }
                        }
                        dragOffset < -threshold && currentIndex < segments.size - 1 -> {
                            // Vuốt sang trái -> chuyển tab sau
                            scope.launch {
                                viewModel.onEvent(ConversationEvent.SegmentChanged(segments[currentIndex + 1]))
                            }
                        }
                    }
                    dragOffset = 0f
                }
            )
    ) {
        AnimatedContent(
            targetState = state.selectedSeg,
            transitionSpec = {
                // Hiệu ứng slide từ trái sang phải với fade
                slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    initialOffsetX = { fullWidth -> fullWidth }
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 400)
                ) togetherWith slideOutHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    targetOffsetX = { fullWidth -> -fullWidth }
                ) + fadeOut(
                    animationSpec = tween(durationMillis = 300)
                )
            }
        ) { selectedSeg ->
            ConversationList(
                state = state,
                navController = navController,
                viewModel = viewModel,
                isDefaultSms = isDefaultSms,
                smsRoleLauncher = smsRoleLauncher
            )
        }
    }
}

@Composable
private fun ConversationList(
    state: ConversationState,
    navController: NavController,
    viewModel: ConversationViewModel,
    isDefaultSms: Boolean,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    when {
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
            Text(
                text = state.error,
                modifier = Modifier.padding(UIConstants.TextPadding),
                color = UIConstants.ErrorColor
            )
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(1.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                // Hiển thị cảnh báo SMS mặc định ở đầu danh sách nếu cần
                if (!isDefaultSms) {
                    item {
                        DefaultSmsWarning(
                            context = LocalContext.current,
                            smsRoleLauncher = smsRoleLauncher
                        )
                    }
                }
                
                items(
                    items = state.conversations,
                    key = { it.threadId }
                ) { conversation ->
                    // Smooth animation cho item với animateContentSize
                    Column {
                        ConversationItem(
                            conversation = conversation,
                            onClick = {
                                if (!state.selectionMode) {
                                    // Tạo route trực tiếp với query parameters thay vì dùng Message2RouteHelper
                                    val route = buildString {
                                        append("chat/${conversation.threadId}")
                                        val threadTitle = conversation.contactName ?: conversation.phoneNumber
                                        if (threadTitle != null) {
                                            append("?threadTitle=${Uri.encode(threadTitle)}")
                                        }
                                    }
                                    navController.navigate(route)
                                } else {
                                    viewModel.onEvent(ConversationEvent.SelectItem(conversation.threadId))
                                }
                            },
                            onLongClick = {
                                viewModel.onEvent(ConversationEvent.ToggleSelectionMode)
                                viewModel.onEvent(ConversationEvent.SelectItem(conversation.threadId))
                            },
                            selectionMode = state.selectionMode,
                            isSelected = conversation.threadId in state.selectedItems,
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