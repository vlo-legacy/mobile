package com.f19.chat.message2.view

import android.annotation.SuppressLint
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message2.viewmodel.Message2ViewModel
import com.f19.chat.message2.state.Message2State
import com.f19.chat.message2.event.Message2Event
import com.f19.designsystem.components.dilog.LDialog
import fzPoppins
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Message2Screen(
    navController: NavController,
    threadId: String,
    threadTitle: String? = null,
    threadText: String? = null,
    threadNumber: String? = null,
    searchedMessageId: Long? = null,
    isRecycleBin: Boolean = false,
    isLaunchedFromShortcut: Boolean = false,
    viewModel: Message2ViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    
    var showAttachmentPicker by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }
    
    var messageText by remember { mutableStateOf("") }
    var isAttachmentPickerVisible by remember { mutableStateOf(false) }
    
    val state by viewModel.state.collectAsState()
    
    // Set initial data when screen is created
    LaunchedEffect(Unit) {
        viewModel.onEvent(Message2Event.SetInitialData(
            threadTitle = threadTitle,
            threadText = threadText,
            threadNumber = threadNumber,
            searchedMessageId = searchedMessageId,
            isRecycleBin = isRecycleBin,
            isLaunchedFromShortcut = isLaunchedFromShortcut
        ))
    }
    
    // Sync messageText with state
    LaunchedEffect(state.messageText) {
        if (state.messageText.isNotEmpty()) {
            messageText = state.messageText
        }
    }
    
    // Launcher cho chọn ảnh
    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onEvent(Message2Event.AddAttachment(it)) }
    }
    
    // Launcher cho chụp ảnh
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            // Xử lý ảnh đã chụp
        }
    }
    
    // Launcher cho chọn file
    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onEvent(Message2Event.AddAttachment(it)) }
    }
    
    // Launcher cho chọn contact
    val contactPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickContact()
    ) { uri: Uri? ->
        uri?.let { viewModel.onEvent(Message2Event.AddContactAttachment(it)) }
    }

    // Load tin nhắn khi màn hình được tạo
    LaunchedEffect(threadId) {
        viewModel.onEvent(Message2Event.LoadMessages(
            threadId = threadId,
            threadTitle = threadTitle,
            threadText = threadText,
            threadNumber = threadNumber,
            searchedMessageId = searchedMessageId,
            isRecycleBin = isRecycleBin,
            isLaunchedFromShortcut = isLaunchedFromShortcut
        ))
    }

    // Set initial position ở cuối danh sách khi load messages lần đầu - giống project cũ
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            // Giống project cũ: set vị trí ban đầu ở cuối, không có animation
            val lastPosition = state.messages.size - 1
            listState.scrollToItem(lastPosition)
            android.util.Log.d("Message2Screen", "Set initial position at bottom: position $lastPosition (no animation)")
        }
    }
    
    // Animation cho tin nhắn mới - giống project cũ (push up effect)
    LaunchedEffect(state.messages.size) {
        if (state.messages.size > 1) { // Chỉ khi có tin nhắn mới thêm vào
            val lastPosition = state.messages.size - 1
            // Giống project cũ: animation mượt mà với push up effect
            // Tin nhắn mới xuất hiện ở cuối, đẩy các tin nhắn cũ lên trên
            listState.animateScrollToItem(lastPosition, scrollOffset = 0)
            android.util.Log.d("Message2Screen", "New message animation: push up effect to position $lastPosition")
        }
    }
    
    // Scroll to bottom khi cần thiết (từ ViewModel) - giống project cũ
    LaunchedEffect(state.shouldScrollToBottom) {
        if (state.shouldScrollToBottom && state.messages.isNotEmpty()) {
            val lastPosition = state.messages.size - 1
            // Giống project cũ: có animation mượt mà khi scroll xuống cuối
            listState.animateScrollToItem(lastPosition)
            android.util.Log.d("Message2Screen", "ViewModel requested scroll to bottom: position $lastPosition (with animation)")
        }
    }
    
    // Scroll to searched message if exists - giống project cũ
    LaunchedEffect(state.searchedMessageId) {
        state.searchedMessageId?.let { messageId ->
            val messageIndex = state.messages.indexOfFirst { it.id == messageId }
            if (messageIndex != -1) {
                // Giống project cũ: có animation mượt mà khi scroll đến tin nhắn được tìm
                listState.animateScrollToItem(messageIndex)
                android.util.Log.d("Message2Screen", "Scroll to searched message: position $messageIndex (with animation)")
            }
        }
    }
    
    // Function để scroll xuống cuối - có thể gọi từ ViewModel
    // Sử dụng LaunchedEffect thay vì function để handle suspend function
    LaunchedEffect(Unit) {
        // Scroll to bottom khi cần thiết
    }

    Scaffold(
        topBar = {
            if (state.isSelectionMode) {
                // Selection mode top bar
                TopAppBar(
                    title = {
                        Text(
                            text = "${state.selectedMessages.size} tin nhắn đã chọn",
                            fontFamily = fzPoppins,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { viewModel.onEvent(Message2Event.ToggleSelectionMode) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Thoát chế độ chọn",
                                tint = Color.Black
                            )
                        }
                    },
                    actions = {
                        // Select all button
                        IconButton(
                            onClick = { viewModel.onEvent(Message2Event.SelectAllMessages) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.SelectAll,
                                contentDescription = "Chọn tất cả",
                                tint = Color.Black
                            )
                        }
                        
                        // Deselect all button
                        IconButton(
                            onClick = { viewModel.onEvent(Message2Event.DeselectAllMessages) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Bỏ chọn tất cả",
                                tint = Color.Black
                            )
                        }
                        
                        // Delete selected messages button
                        IconButton(
                            onClick = {
                                // TODO: Show delete confirmation dialog
                                state.selectedMessages.forEach { messageId ->
                                    viewModel.onEvent(Message2Event.DeleteMessage(messageId))
                                }
                                viewModel.onEvent(Message2Event.ToggleSelectionMode)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Xóa tin nhắn đã chọn",
                                tint = Color.Red
                            )
                        }
                    }
                )
            } else {
                // Normal top bar
                TopAppBar(
                    title = {
                        Text(
                            text = state.conversationTitle ?: "Tin nhắn",
                            fontFamily = fzPoppins,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = Color.Black
                            )
                        }
                    },
                    actions = {
                        // Refresh button
                        IconButton(
                            onClick = { viewModel.onEvent(Message2Event.RefreshMessages) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Làm mới",
                                tint = Color.Black
                            )
                        }
                        
                        // Permission status button
                        IconButton(
                            onClick = { viewModel.onEvent(Message2Event.UpdatePermissionStatus) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Trạng thái quyền",
                                tint = Color.Black
                            )
                        }
                        
                        // Selection mode button
                        IconButton(
                            onClick = { viewModel.onEvent(Message2Event.ToggleSelectionMode) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = "Chế độ chọn",
                                tint = Color.Black
                            )
                        }
                        
                        // Menu overflow
                        var showMenu by remember { mutableStateOf(false) }
                        
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Thêm tùy chọn",
                                    tint = Color.Black
                                )
                            }
                            
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Chi tiết cuộc trò chuyện") },
                                    onClick = {
                                        showMenu = false
                                        // TODO: Navigate to conversation details
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Đổi tên") },
                                    onClick = {
                                        showMenu = false
                                        showRenameDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Chặn số") },
                                    onClick = {
                                        showMenu = false
                                        showBlockDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Xóa cuộc trò chuyện") },
                                    onClick = {
                                        showMenu = false
                                        showDeleteDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Kiểm tra SMS mặc định") },
                                    onClick = {
                                        showMenu = false
                                        viewModel.onEvent(Message2Event.CheckDefaultSmsApp)
                                    }
                                )
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (state.messages.size > 20) {
                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            listState.animateScrollToItem(state.messages.size - 1)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .padding(bottom = 80.dp), // Tránh đè lên MessageInputArea
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Cuộn xuống cuối"
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5))
            ) {
                // Danh sách tin nhắn
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.messages,
                        key = { it.id }
                    ) { message ->
                        // Animation cho tin nhắn mới - mượt mà như project cũ với stagger effect
                        val messageIndex = state.messages.indexOf(message)
                        val isNewMessage = messageIndex >= state.messages.size - 3 // Chỉ 3 tin nhắn cuối mới có animation
                        
                        AnimatedVisibility(
                            visible = true,
                            enter = if (isNewMessage) {
                                slideInVertically(
                                    initialOffsetY = { it * 3 }, // Slide từ dưới lên xa hơn
                                    animationSpec = tween(
                                        durationMillis = 500 + (messageIndex * 100), // Stagger effect
                                        easing = FastOutSlowInEasing
                                    )
                                ) + fadeIn(
                                    animationSpec = tween(
                                        durationMillis = 400 + (messageIndex * 80), // Stagger fade
                                        easing = FastOutSlowInEasing
                                    )
                                )
                            } else {
                                // Tin nhắn cũ không có animation
                                slideInVertically(
                                    initialOffsetY = { 0 },
                                    animationSpec = tween(durationMillis = 0)
                                ) + fadeIn(animationSpec = tween(durationMillis = 0))
                            },
                            exit = slideOutVertically(
                                targetOffsetY = { -it * 2 }, // Slide lên trên xa hơn
                                animationSpec = tween(
                                    durationMillis = 300,
                                    easing = FastOutLinearInEasing
                                )
                            ) + fadeOut(
                                animationSpec = tween(
                                    durationMillis = 300,
                                    easing = FastOutLinearInEasing
                                )
                            )
                        ) {
                            MessageItem(
                                message = message,
                                isFromMe = message.isFromMe,
                                onLongClick = {
                                    // TODO: Show message options
                                },
                                isSelectionMode = state.isSelectionMode,
                                isSelected = state.selectedMessages.contains(message.id),
                                onSelectionChange = { isSelected ->
                                    if (isSelected) {
                                        viewModel.onEvent(Message2Event.SelectMessage(message.id))
                                    } else {
                                        viewModel.onEvent(Message2Event.DeselectMessage(message.id))
                                    }
                                }
                            )
                        }
                    }
                    
                    // Loading indicator khi đang tải tin nhắn cũ
                    if (state.isLoadingOlderMessages) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                
                // Khu vực nhập tin nhắn
                MessageInputArea(
                    messageText = messageText,
                    onMessageTextChange = { 
                        messageText = it
                        viewModel.onEvent(Message2Event.UpdateMessageText(it))
                    },
                    onSendClick = {
                        if (messageText.isNotEmpty()) {
                            viewModel.onEvent(Message2Event.SendMessage(messageText, state.threadId.toString()))
                            messageText = ""
                            
                            // Smooth scroll to bottom with animation
                            scope.launch {
                                listState.animateScrollToItem(
                                    index = state.messages.size,
                                    scrollOffset = 0
                                )
                            }
                        }
                    },
                    onAttachmentClick = {
                        isAttachmentPickerVisible = !isAttachmentPickerVisible
                    },
                    isAttachmentPickerVisible = isAttachmentPickerVisible,
                    onImagePickerClick = { imagePickerLauncher.launch("image/*") },
                    onCameraClick = { /* TODO: Implement camera */ },
                    onFilePickerClick = { filePickerLauncher.launch("*/*") },
                    onContactPickerClick = { contactPickerLauncher.launch() },
                    onScheduleClick = { showScheduleDialog = true }
                )
            }
        }
    }
    
    // Dialogs
    if (showBlockDialog) {
        BlockNumberDialog(
            onDismiss = { showBlockDialog = false },
            onConfirm = {
                viewModel.onEvent(Message2Event.BlockNumber(state.participants.firstOrNull()))
                showBlockDialog = false
            }
        )
    }
    
    if (showDeleteDialog) {
        DeleteConversationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                viewModel.onEvent(Message2Event.DeleteConversation(state.threadId))
                showDeleteDialog = false
                navController.popBackStack()
            }
        )
    }
    
    if (showRenameDialog) {
        RenameConversationDialog(
            currentName = state.conversationTitle ?: "",
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                viewModel.onEvent(Message2Event.RenameConversation(newName))
                showRenameDialog = false
            }
        )
    }
    
    if (showScheduleDialog) {
        ScheduleMessageDialog(
            onDismiss = { showScheduleDialog = false },
            onConfirm = { scheduledTime ->
                viewModel.onEvent(Message2Event.ScheduleMessage(messageText, scheduledTime))
                showScheduleDialog = false
                messageText = ""
            }
        )
    }
}

@Composable
fun MessageItem(
    message: com.f19.chat.message2.model.Message,
    isFromMe: Boolean,
    onLongClick: () -> Unit,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onSelectionChange: ((Boolean) -> Unit)? = null
) {
    val alignment = if (isFromMe) Alignment.End else Alignment.Start
    val backgroundColor = if (isFromMe) Color(0xFFDCF8C6) else Color.White
    val textColor = if (isFromMe) Color.Black else Color.Black

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        // Checkbox for selection mode
        if (isSelectionMode) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onSelectionChange,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onLongClick() },
            horizontalAlignment = alignment
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isFromMe) 16.dp else 4.dp,
                            bottomEnd = if (isFromMe) 4.dp else 16.dp
                        )
                    )
                    .background(backgroundColor)
                    .padding(12.dp)
            ) {
                Text(
                    text = message.content,
                    color = textColor,
                    fontFamily = fzPoppins,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formatMessageTime(message.timestamp),
                color = Color.Gray,
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
fun MessageInputArea(
    messageText: String,
    onMessageTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachmentClick: () -> Unit,
    isAttachmentPickerVisible: Boolean,
    onImagePickerClick: () -> Unit,
    onCameraClick: () -> Unit,
    onFilePickerClick: () -> Unit,
    onContactPickerClick: () -> Unit,
    onScheduleClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // Attachment picker
        if (isAttachmentPickerVisible) {
            AttachmentPicker(
                onImagePickerClick = onImagePickerClick,
                onCameraClick = onCameraClick,
                onFilePickerClick = onFilePickerClick,
                onContactPickerClick = onContactPickerClick,
                onScheduleClick = onScheduleClick
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Input area
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            // Attachment button
            IconButton(
                onClick = onAttachmentClick,
                modifier = Modifier.size(40.dp)
            ) {
                val rotation by animateFloatAsState(
                    targetValue = if (isAttachmentPickerVisible) -135f else 0f,
                    animationSpec = tween(500),
                    label = "rotation"
                )

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Đính kèm",
                    modifier = Modifier.rotate(rotation),
                    tint = Color.Gray
                )
            }

            // Message input
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .padding(vertical = 8.dp)
                    .background(
                        Color(0xFFF0F0F0),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                BasicTextField(
                    value = messageText,
                    onValueChange = onMessageTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontFamily = fzPoppins,
                        fontSize = 14.sp,
                        color = Color.Black
                    ),
                    maxLines = 4
                )

                if (messageText.isEmpty()) {
                    Text(
                        text = "Nhập tin nhắn...",
                        color = Color.Gray,
                        fontFamily = fzPoppins,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }
            }

            // Send button
            IconButton(
                onClick = onSendClick,
                enabled = messageText.isNotEmpty(),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Gửi",
                    tint = if (messageText.isNotEmpty()) Color(0xFF2196F3) else Color.Gray
                )
            }
        }
    }
}

@Composable
fun AttachmentPicker(
    onImagePickerClick: () -> Unit,
    onCameraClick: () -> Unit,
    onFilePickerClick: () -> Unit,
    onContactPickerClick: () -> Unit,
    onScheduleClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Chọn loại đính kèm",
            fontFamily = fzPoppins,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AttachmentButton(
                icon = Icons.Default.Photo,
                label = "Ảnh",
                onClick = onImagePickerClick,
                backgroundColor = Color(0xFFE3F2FD)
            )

            AttachmentButton(
                icon = Icons.Default.CameraAlt,
                label = "Chụp",
                onClick = onCameraClick,
                backgroundColor = Color(0xFFF3E5F5)
            )

            AttachmentButton(
                icon = Icons.Default.AttachFile,
                label = "File",
                onClick = onFilePickerClick,
                backgroundColor = Color(0xFFE8F5E8)
            )

            AttachmentButton(
                icon = Icons.Default.Person,
                label = "Liên hệ",
                onClick = onContactPickerClick,
                backgroundColor = Color(0xFFFFF3E0)
            )

            AttachmentButton(
                icon = Icons.Default.Schedule,
                label = "Lên lịch",
                onClick = onScheduleClick,
                backgroundColor = Color(0xFFFCE4EC)
            )
        }
    }
}

@Composable
fun AttachmentButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    backgroundColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(backgroundColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.Black,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontFamily = fzPoppins,
            fontSize = 12.sp,
            color = Color.Black,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BlockNumberDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    LDialog(
        titleText = "Chặn số",
        descriptionText = "Bạn có muốn chặn số điện thoại này không?",
        confirmText = "Chặn",
        dismissText = "Hủy",
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun DeleteConversationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    LDialog(
        titleText = "Xóa cuộc trò chuyện",
        descriptionText = "Bạn có muốn xóa toàn bộ cuộc trò chuyện này không?",
        confirmText = "Xóa",
        dismissText = "Hủy",
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}

@Composable
fun RenameConversationDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var newName by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Đổi tên cuộc trò chuyện",
                fontFamily = fzPoppins,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            BasicTextField(
                value = newName,
                onValueChange = { newName = it },
                textStyle = TextStyle(
                    fontFamily = fzPoppins,
                    fontSize = 16.sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                    .padding(16.dp)
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(newName) }
            ) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun ScheduleMessageDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var selectedTime by remember { mutableStateOf(System.currentTimeMillis() + 60000) } // 1 phút sau

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Lên lịch gửi tin nhắn",
                fontFamily = fzPoppins,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column {
                Text(
                    text = "Chọn thời gian gửi:",
                    fontFamily = fzPoppins,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // TODO: Add time picker
                Text(
                    text = "Thời gian: ${formatMessageTime(selectedTime / 1000)}",
                    fontFamily = fzPoppins,
                    fontSize = 14.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selectedTime) }
            ) {
                Text("Lên lịch")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Hủy")
            }
        }
    )
}

private fun formatMessageTime(timestamp: Long): String {
    val date = Date(timestamp * 1000)
    val now = Date()
    val diff = now.time - date.time

    return when {
        diff < 60000 -> "Vừa xong" // 1 phút
        diff < 3600000 -> "${diff / 60000} phút trước" // 1 giờ
        diff < 86400000 -> "${diff / 3600000} giờ trước" // 1 ngày
        else -> {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.format(date)
        }
    }
}
