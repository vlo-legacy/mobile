package com.f19.chat.message2.view

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.imePadding

import androidx.compose.ui.draw.shadow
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Forward
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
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

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.WindowInsets
import kotlinx.coroutines.delay
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import com.f19.chat.R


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
    
    // SIM selector state giống hệt @message/
    val simInfoList by viewModel.simInfoList.collectAsState()
    val selectedSim by viewModel.selectedSim.collectAsState()
    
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
                // Selection mode top bar - giống với MessageScreen cũ
                TopAppBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp),
                    title = {
                        Text(
                            text = "${state.selectedMessages.size} mục",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fzPoppins,
                            color = Color.Black
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .size(20.dp), 
                            onClick = {
                                viewModel.onEvent(Message2Event.ToggleSelectionMode)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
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
                            // Delete button
                            IconButton(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(20.dp),
                                onClick = {
                                    showDeleteDialog = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Xóa",
                                    tint = Color.Black
                                )
                            }

                            // Select all / Deselect all button
                            val allSelected = state.selectedMessages.size == state.messages.size
                            IconButton(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(20.dp),
                                onClick = {
                                    if (allSelected) {
                                        viewModel.onEvent(Message2Event.DeselectAllMessages)
                                    } else {
                                        viewModel.onEvent(Message2Event.SelectAllMessages)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (allSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                    contentDescription = if (allSelected) "Bỏ chọn tất cả" else "Chọn tất cả",
                                    tint = if (!allSelected) Color.Black else Color(0xFF24A85D),
                                    modifier = Modifier.size(20.dp)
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
            } else {
                // Normal top bar - giống với MessageScreen cũ
                TopAppBar(
                    title = {
                        Text(
                            text = state.conversationTitle ?: "Tin nhắn",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),
                                letterSpacing = 0.25.sp,
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại"
                            )
                        }
                    },
                    actions = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Call button
                            IconButton(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(24.dp),
                                onClick = {
                                    // TODO: Implement call functionality
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Gọi điện",
                                    tint = Color.Black
                                )
                            }
                            
                            // Video call button
                            IconButton(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(24.dp),
                                onClick = {
                                    // TODO: Implement video call functionality
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "Gọi video",
                                    tint = Color.Black
                                )
                            }
                            
                            // Menu overflow
                            var showMenu by remember { mutableStateOf(false) }
                            
                            Box {
                                IconButton(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(24.dp),
                                    onClick = { showMenu = true }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Thêm tùy chọn",
                                        tint = Color.Black
                                    )
                                }
                                
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    containerColor = Color.White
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
                        Spacer(modifier = Modifier.width(4.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White,
                        titleContentColor = Color.White
                    )
                )
            }
        },
        floatingActionButton = {
            // Chỉ hiển thị FAB khi có nhiều tin nhắn
            if (state.messages.size > 10) {
                var showFab by remember { mutableStateOf(true) }
                
                // Logic giống hệt 100% @Messages/ với SCROLL_TO_BOTTOM_FAB_LIMIT = 20
                LaunchedEffect(listState) {
                    snapshotFlow { 
                        val lastVisibleItemPosition = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                        val totalItems = state.messages.size
                        // Giống hệt @Messages/: SCROLL_TO_BOTTOM_FAB_LIMIT = 20
                        val isCloseToBottom = lastVisibleItemPosition >= totalItems - 20
                        !isCloseToBottom // FAB hiển thị khi KHÔNG ở gần cuối
                    }
                        .collect { shouldShowFab ->
                            showFab = shouldShowFab
                        }
                }
                
                if (showFab) {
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
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding() // Cần thiết cho Compose
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White) // Màn hình thành trắng
            ) {
                // Nhóm tin nhắn theo ngày giống hệt @Messages/
                val groupedMessages = remember(state.messages) {
                    val items = mutableListOf<Any>()
                    val sortedMessages = state.messages.sortedBy { it.timestamp }
                    
                    var prevDateTime = 0L
                    val MIN_DATE_TIME_DIFF_SECS = 300L // 5 phút giống hệt @Messages/
                    
                    for (i in sortedMessages.indices) {
                        val message = sortedMessages[i]
                        
                        // Chỉ hiển thị date header khi chênh lệch thời gian > 5 phút
                        if (message.timestamp - prevDateTime > MIN_DATE_TIME_DIFF_SECS * 1000) {
                            items.add(DateHeader(message.timestamp))
                            prevDateTime = message.timestamp
                        }
                        
                        // Kiểm tra xem có phải tin nhắn cuối cùng trong cùng phút VÀ cùng loại không
                        val isLastMessageInSameMinuteAndType = if (i < sortedMessages.size - 1) {
                            val nextMessage = sortedMessages[i + 1]
                            val currentMinute = message.timestamp / (60 * 1000) // Chuyển về phút
                            val nextMinute = nextMessage.timestamp / (60 * 1000)
                            val currentType = message.isFromMe // true = gửi, false = nhận
                            val nextType = nextMessage.isFromMe
                            
                            // Chỉ ẩn giờ khi: cùng phút VÀ cùng loại (cùng gửi hoặc cùng nhận)
                            currentMinute != nextMinute || currentType != nextType
                        } else {
                            true // Tin nhắn cuối cùng
                        }
                        
                        // Thêm message với thông tin về việc có hiển thị giờ hay không
                        items.add(MessageWithTimeInfo(message, isLastMessageInSameMinuteAndType))
                    }
                    items
                }
                
                // Danh sách tin nhắn
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        top = 16.dp,
                        bottom = 16.dp + 100.dp // Thêm padding bottom để tránh bị che bởi input area
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = groupedMessages,
                        key = { 
                            when (it) {
                                is DateHeader -> "date_${it.timestamp}"
                                is com.f19.chat.message2.model.Message -> it.id.toString()
                                else -> it.hashCode().toString()
                            }
                        }
                    ) { item ->
                        when (item) {
                            is DateHeader -> {
                                // Header ngày giống hệt @Messages/
                                DateHeaderItem(timestamp = item.timestamp)
                            }
                            is MessageWithTimeInfo -> {
                                val message = item.message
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
                                        showTime = item.showTime, // Truyền thông tin có hiển thị giờ hay không
                                        onLongClick = {
                                            // Long click để vào selection mode - giống với MessageScreen cũ
                                            if (!state.isSelectionMode) {
                                                viewModel.onEvent(Message2Event.ToggleSelectionMode)
                                                viewModel.onEvent(Message2Event.SelectMessage(message.id))
                                            }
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
                
                // Khu vực nhập tin nhắn - giống với MessageScreen cũ
                if (state.isSelectionMode) {
                    // UI cho chế độ selection - giống với MessageScreen cũ
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.3.dp)
                            .shadow(
                                elevation = 0.3.dp, 
                                shape = RoundedCornerShape(0.dp), 
                                clip = false
                            )
                    ) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Bottom actions cho selection mode - giống với MessageScreen cũ
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.selectedMessages.size == 1) {
                            // Khi chọn 1 tin nhắn: Sao chép, Xoá, Chia sẻ, Chuyển tiếp, Thêm (mỗi item chiếm 1/5 chiều rộng)
                            SelectionActionItem(
                                icon = Icons.Default.ContentCopy,
                                label = "Sao chép",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // TODO: Implement copy functionality
                                    viewModel.onEvent(Message2Event.DeselectAllMessages)
                                    viewModel.onEvent(Message2Event.ToggleSelectionMode)
                                }
                            )

                            SelectionActionItem(
                                icon = Icons.Default.Delete,
                                label = "Xoá",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    showDeleteDialog = true
                                }
                            )

                            SelectionActionItem(
                                icon = Icons.Default.Share,
                                label = "Chia sẻ",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // TODO: Implement share functionality
                                    viewModel.onEvent(Message2Event.DeselectAllMessages)
                                    viewModel.onEvent(Message2Event.ToggleSelectionMode)
                                }
                            )

                            SelectionActionItem(
                                icon = Icons.Default.Forward,
                                label = "Chuyển tiếp",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // TODO: Implement forward functionality
                                    viewModel.onEvent(Message2Event.DeselectAllMessages)
                                    viewModel.onEvent(Message2Event.ToggleSelectionMode)
                                }
                            )

                            SelectionActionItem(
                                icon = Icons.Default.MoreVert,
                                label = "Thêm",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // TODO: Implement more functionality
                                    viewModel.onEvent(Message2Event.DeselectAllMessages)
                                    viewModel.onEvent(Message2Event.ToggleSelectionMode)
                                }
                            )
                        } else {
                            // Khi chọn nhiều tin nhắn: chỉ Xoá và Chuyển tiếp (mỗi item chiếm 1/2 chiều rộng)
                            SelectionActionItem(
                                icon = Icons.Default.Delete,
                                label = "Xoá",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    showDeleteDialog = true
                                }
                            )

                            SelectionActionItem(
                                icon = Icons.Default.Forward,
                                label = "Chuyển tiếp",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // TODO: Implement forward functionality
                                    viewModel.onEvent(Message2Event.DeselectAllMessages)
                                    viewModel.onEvent(Message2Event.ToggleSelectionMode)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    // UI bình thường cho việc gửi tin nhắn - giống với MessageScreen cũ
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.3.dp)
                            .shadow(
                                elevation = 0.3.dp, 
                                shape = RoundedCornerShape(
                                    topStart = 0.dp,
                                    topEnd = 0.dp,
                                    bottomEnd = 0.dp,
                                    bottomStart = 0.dp
                                ), 
                                clip = false
                            )
                    ) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Input field với keyboard handling
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding() // Cần thiết để đẩy input area lên
                            .windowInsetsPadding(WindowInsets.navigationBars) // Xử lý navigation bar
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { newText ->
                                messageText = newText
                                viewModel.onEvent(Message2Event.UpdateMessageText(newText))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(51.dp)
                                .padding(horizontal = 12.dp),
                            placeholder = {
                                Text(
                                    "Gửi SMS", 
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFFA1A1A1),
                                    )
                                )
                            },
                            shape = RoundedCornerShape(100.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0x33000000),
                                unfocusedBorderColor = Color(0x33000000),
                            ),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF333333)
                            ),
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Send,
                                keyboardType = KeyboardType.Text
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = {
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
                                        
                                        // Auto-scroll khi keyboard hiện để đảm bảo input area luôn hiển thị
                                        scope.launch {
                                            delay(150) // Đợi keyboard animation hoàn thành
                                            listState.animateScrollToItem(
                                                index = state.messages.size,
                                                scrollOffset = 0
                                            )
                                        }
                                    }
                                }
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Bottom toolbar - giống với MessageScreen cũ
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sms,
                                        contentDescription = "SMS",
                                        tint = Color(0xFF24A85D),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // SIM selector giống hệt @message/
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable {
                                            // Toggle giữa các SIM có sẵn
                                            if (simInfoList.size > 1) {
                                                val currentIndex = simInfoList.indexOf(selectedSim)
                                                val nextIndex =
                                                    if (currentIndex >= 0 && currentIndex < simInfoList.size - 1) {
                                                        currentIndex + 1
                                                    } else {
                                                        0
                                                    }
                                                val nextSim = simInfoList[nextIndex]
                                                viewModel.selectSim(nextSim)

                                                // Hiển thị Toast thông báo đã chuyển SIM
                                                val simNumber = nextIndex + 1
                                                val simName = nextSim.displayName

                                                // Sử dụng context thay vì LocalContext.current trong clickable
                                                Toast.makeText(
                                                    context,
                                                    "SIM$simNumber - $simName",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }, contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = com.f19.resource.R.drawable.ic_sim_app),
                                        contentDescription = "SIM",
                                        tint = Color(0xFF9E9E9E),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(text = selectedSim?.let { sim ->
                                        // Hiển thị số SIM dựa trên vị trí trong danh sách (1, 2, 3...)
                                        val simIndex = simInfoList.indexOf(sim)
                                        if (simIndex >= 0) {
                                            (simIndex + 1).toString()
                                        } else {
                                            "1"
                                        }
                                    } ?: "1",
                                        color = Color(0xFF9E9E9E),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = fzPoppins)
                                }
                                Icon(
                                    imageVector = Icons.Default.EmojiEmotions,
                                    contentDescription = "Emoji",
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { 
                                            // TODO: Implement emoji picker
                                        }
                                )
                                
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "Đính kèm",
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable {
                                            isAttachmentPickerVisible = !isAttachmentPickerVisible
                                        }
                                )

                                Icon(
                                    painter = painterResource(id = com.f19.resource.R.drawable.ic_loaction_profile),
                                    contentDescription = "Vị trí",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable {
                                        }
                                )
                                IconButton(
                                    onClick = {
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
                                    enabled = messageText.isNotEmpty()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(
                                                color = if (messageText.isNotEmpty()) Color(0xFF24A85D) else Color.Gray, 
                                                shape = CircleShape
                                            ), 
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = "Gửi",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        
                        if (isAttachmentPickerVisible) {
                            Spacer(modifier = Modifier.height(16.dp))
                            AttachmentPicker(
                                onImagePickerClick = { imagePickerLauncher.launch("image/*") },
                                onCameraClick = { /* TODO: Implement camera */ },
                                onFilePickerClick = { filePickerLauncher.launch("*/*") },
                                onContactPickerClick = { contactPickerLauncher.launch() },
                                onScheduleClick = { showScheduleDialog = true }
                            )
                        }
                    }
                }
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
    showTime: Boolean = true, // Mặc định hiển thị giờ
    onLongClick: () -> Unit,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onSelectionChange: ((Boolean) -> Unit)? = null
) {
    val alignment = if (isFromMe) Alignment.End else Alignment.Start
    val backgroundColor = if (isFromMe) Color(0xFFDCF8C6) else Color(0xFFF4F4F4) // Tin nhắn nhận: #F4F4F4
    val textColor = if (isFromMe) Color.Black else Color.Black

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isFromMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = (LocalConfiguration.current.screenWidthDp * 0.8f).dp) // Chỉ chiếm 80% chiều rộng màn hình
                .padding(horizontal = 24.dp) // Thêm margin 24dp ở 2 bên
                .clickable { 
                    if (isSelectionMode) {
                        onSelectionChange?.invoke(!isSelected)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            if (isSelectionMode) {
                                onSelectionChange?.invoke(!isSelected)
                            }
                        },
                        onLongPress = {
                            onLongClick()
                        }
                    )
                },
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

            // Chỉ hiển thị giờ khi showTime = true
            if (showTime) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = formatMessageTimeOnly(message.timestamp), // Chỉ hiển thị giờ vì đã có DateHeader ở trên
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // Icon selection bên phải khi ở selection mode - giống hệt @message/
        if (isSelectionMode) {
            Icon(
                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (isSelected) "Đã chọn" else "Chưa chọn",
                tint = if (isSelected) Color(0xFF24A85D) else Color.Gray,
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
                    .clickable { onSelectionChange?.invoke(!isSelected) }
            )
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
fun SelectionActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    label: String, 
    modifier: Modifier = Modifier, 
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable { onClick() }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF333333),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label, 
            style = TextStyle(
                fontSize = 10.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF333333)
            )
        )
    }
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

// Function mới: chỉ hiển thị giờ (vì đã có DateHeader hiển thị ngày)
private fun formatMessageTimeOnly(timestamp: Long): String {
    val date = Date(timestamp * 1000)
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault()) // Chỉ hiển thị giờ:phút
    return sdf.format(date)
}

// Data class cho Date Header giống hệt @Messages/ ThreadDateTime
data class DateHeader(val timestamp: Long)

// Data class để chứa message và thông tin về việc có hiển thị giờ hay không
data class MessageWithTimeInfo(
    val message: com.f19.chat.message2.model.Message,
    val showTime: Boolean // true = hiển thị giờ, false = không hiển thị giờ
)

// Composable cho Date Header giống hệt @Messages/
@Composable
fun DateHeaderItem(timestamp: Long) {
    // Debug: in ra timestamp để kiểm tra
    println("DateHeader timestamp: $timestamp")
    
    // Xử lý timestamp giống hệt formatMessageTime (nhân với 1000)
    val actualTimestamp = if (timestamp < 1000000000000L) timestamp * 1000 else timestamp
    val calendar = Calendar.getInstance().apply { timeInMillis = actualTimestamp }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    
    val dateText = when {
        calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "Hôm nay"
        calendar.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
        calendar.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "Hôm qua"
        else -> {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            dateFormat.format(calendar.time)
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Style giống hệt CSS: display: inline-flex, padding: 4px 20px, justify-content: center, align-items: center, gap: 10px, border-radius: 100px, background: #E3E3E3
        Row(
            modifier = Modifier
                .background(
                    color = Color(0xFFE3E3E3), // #E3E3E3
                    shape = RoundedCornerShape(100.dp) // border-radius: 100px
                )
                .padding(horizontal = 20.dp, vertical = 4.dp), // padding: 4px 20px
            horizontalArrangement = Arrangement.Center, // justify-content: center
            verticalAlignment = Alignment.CenterVertically // align-items: center
        ) {
            Text(
                text = dateText,
                color = Color.Black, // Màu text đen để dễ đọc trên background #E3E3E3
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                textAlign = TextAlign.Center
            )
        }
    }
}
