package com.f19.chat.message2.view

import android.annotation.SuppressLint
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import com.f19.chat.message.view.widget.EmojiPicker
import com.f19.chat.message.view.widget.MessageDropdownMenuItems
import com.f19.chat.message2.viewmodel.Message2ViewModel
import com.f19.chat.message2.state.Message2State
import com.f19.chat.message2.event.Message2Event
import com.f19.common.Events
import com.f19.designsystem.components.dilog.LDialog
import com.f19.designsystem.constants.DeviceUtils
import fzPoppins
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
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
    var showEmojiPicker by remember { mutableStateOf(false) }
    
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

    // Set initial position ở cuối danh sách khi load messages lần đầu
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty() && state.messages.size <= 30) { // Chỉ scroll khi load lần đầu (<= 30 tin nhắn)
            // Tính toán vị trí cuối cùng với grouped messages
            val groupedMessages = groupMessagesByDate(state.messages)
            val totalItems = groupedMessages.sumOf { it.second.size + 1 } // +1 cho mỗi header
            val lastPosition = totalItems - 1
            listState.scrollToItem(lastPosition)
            android.util.Log.d("Message2Screen", "Set initial position at bottom: position $lastPosition")
        }
    }
    
    // Tự động scroll xuống cuối khi có tin nhắn mới - chỉ khi gửi tin nhắn mới
    LaunchedEffect(state.shouldScrollToBottom) {
        if (state.shouldScrollToBottom && state.messages.isNotEmpty()) {
            // Tính toán vị trí cuối cùng với grouped messages
            val groupedMessages = groupMessagesByDate(state.messages)
            val totalItems = groupedMessages.sumOf { it.second.size + 1 } // +1 cho mỗi header
            val lastPosition = totalItems - 1
            listState.animateScrollToItem(lastPosition)
            android.util.Log.d("Message2Screen", "ViewModel requested scroll to bottom: position $lastPosition")
        }
    }
    
    // Scroll to searched message if exists - giống project cũ
    LaunchedEffect(state.searchedMessageId) {
        state.searchedMessageId?.let { messageId ->
            val messageIndex = state.messages.indexOfFirst { it.id == messageId }
            if (messageIndex != -1) {
                // Tính toán vị trí thực tế trong grouped messages
                val groupedMessages = groupMessagesByDate(state.messages)
                var actualPosition = 0
                var found = false
                
                for ((_, messages) in groupedMessages) {
                    if (!found) {
                        actualPosition += 1 // +1 cho header
                        val messageInGroupIndex = messages.indexOfFirst { it.id == messageId }
                        if (messageInGroupIndex != -1) {
                            actualPosition += messageInGroupIndex
                            found = true
                        } else {
                            actualPosition += messages.size
                        }
                    }
                }
                
                if (found) {
                    // Giống project cũ: có animation mượt mà khi scroll đến tin nhắn được tìm
                    listState.animateScrollToItem(actualPosition)
                    android.util.Log.d("Message2Screen", "Scroll to searched message: position $actualPosition (with animation)")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            if (state.isSelectionMode) {
                MessageTopAppBar(
                    title = {
                        Text(
                            text = "${state.selectedMessages.size} mục",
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
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(20.dp),
                            onClick = {
                                if (state.selectedMessages.size == state.messages.size) {
                                    viewModel.onEvent(Message2Event.DeselectAllMessages)
                                } else {
                                    viewModel.onEvent(Message2Event.SelectAllMessages)
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(id = com.f19.resource.R.drawable.ic_check_star),
                                contentDescription = "Xóa",
                                tint = Color.Black
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(20.dp),
                            onClick = {
                                if (state.selectedMessages.size == state.messages.size) {
                                    viewModel.onEvent(Message2Event.DeselectAllMessages)
                                } else {
                                    viewModel.onEvent(Message2Event.SelectAllMessages)
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(id = if (state.selectedMessages.size == state.messages.size) com.f19.resource.R.drawable.ic_select else com.f19.resource.R.drawable.ic_deselect),
                                contentDescription = "Chọn",
                                tint = if (state.selectedMessages.size == state.messages.size) Color(0xFF24A85D) else Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                )
            } else {
                MessageTopAppBar(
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
                                contentDescription = "Quay lại",
                                tint = Color.Black
                            )
                        }
                    },
                    actions = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                                                        // Test EventBus button
                            IconButton(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(24.dp),
                                onClick = { 
                                    android.util.Log.d("Message2Screen", "Testing EventBus manually...")
                                    viewModel.postRefreshEvent()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Test EventBus",
                                    tint = Color.Blue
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
                                    MessageDropdownMenuItems(
                                        onItemClick = {
                                        },
                                        onBlockNumber = {

                                        },
                                        onUnblockNumber = {

                                        },
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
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
                    // Nhóm tin nhắn theo ngày
                    val groupedMessages = groupMessagesByDate(state.messages)
                    
                    groupedMessages.forEach { (dateHeader, messages) ->
                        // Header ngày
                        item {
                            DateHeader(dateHeader)
                        }
                        
                        // Tin nhắn trong ngày
                        items(items = messages) { message ->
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
                                        // Long press enters selection mode
                                        if (!state.isSelectionMode) {
                                            viewModel.onEvent(Message2Event.ToggleSelectionMode)
                                        }
                                        // Select this message when entering selection mode
                                        viewModel.onEvent(Message2Event.SelectMessage(message.id))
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
                
                // Endless scroll listener - load tin nhắn cũ khi scroll lên đầu
                LaunchedEffect(listState) {
                    snapshotFlow { listState.layoutInfo.visibleItemsInfo }
                        .collect { visibleItems ->
                            val firstVisibleItem = visibleItems.firstOrNull()
                            if (firstVisibleItem != null && firstVisibleItem.index <= 2) {
                                // Khi scroll gần đến đầu, trigger lazy loading
                                // Chỉ trigger nếu không đang loading và có ít nhất 30 tin nhắn
                                if (!state.isLoadingOlderMessages && state.messages.size >= 30) {
                                    viewModel.onEvent(Message2Event.LoadOlderMessages(state.threadId.toString()))
                                }
                            }
                        }
                }
                
                // Khu vực nhập tin nhắn - giống ChatScreen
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
                            
                            // Tự động scroll xuống cuối khi gửi tin nhắn
                            scope.launch {
                                // Tính toán vị trí cuối cùng với grouped messages
                                val groupedMessages = groupMessagesByDate(state.messages)
                                val totalItems = groupedMessages.sumOf { it.second.size + 1 } // +1 cho mỗi header
                                listState.animateScrollToItem(
                                    index = totalItems,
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
                    onScheduleClick = { showScheduleDialog = true },
                    showEmojiPicker = showEmojiPicker,
                    onEmojiPickerToggle = { showEmojiPicker = !showEmojiPicker },
                    onEmojiSelected = { emoji ->
                        messageText += emoji
                    }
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

// Hàm nhóm tin nhắn theo ngày
private fun groupMessagesByDate(messages: List<com.f19.chat.message2.model.Message>): List<Pair<String, List<com.f19.chat.message2.model.Message>>> {
    if (messages.isEmpty()) return emptyList()
    
    val grouped = mutableMapOf<String, MutableList<com.f19.chat.message2.model.Message>>()
    
    messages.forEach { message ->
        val dateHeader = getDateHeader(message.timestamp)
        if (!grouped.containsKey(dateHeader)) {
            grouped[dateHeader] = mutableListOf()
        }
        grouped[dateHeader]?.add(message)
    }
    
    // Sắp xếp theo thứ tự thời gian (cũ nhất trước)
    return grouped.entries
        .sortedBy { (_, messages) -> messages.first().timestamp }
        .map { (dateHeader, messages) -> dateHeader to messages }
}

// Hàm tạo header ngày
private fun getDateHeader(timestamp: Long): String {
    val messageDate = Date(timestamp * 1000)
    val now = Date()
    val calendar = Calendar.getInstance()
    val messageCalendar = Calendar.getInstance()
    
    calendar.time = now
    messageCalendar.time = messageDate
    
    return when {
        // Hôm nay
        calendar.get(Calendar.YEAR) == messageCalendar.get(Calendar.YEAR) &&
        calendar.get(Calendar.DAY_OF_YEAR) == messageCalendar.get(Calendar.DAY_OF_YEAR) -> {
            "Hôm nay"
        }
        // Hôm qua
        calendar.get(Calendar.YEAR) == messageCalendar.get(Calendar.YEAR) &&
        calendar.get(Calendar.DAY_OF_YEAR) == messageCalendar.get(Calendar.DAY_OF_YEAR) + 1 -> {
            "Hôm qua"
        }
        // Ngày khác
        else -> {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.format(messageDate)
        }
    }
}

@Composable
fun DateHeader(dateHeader: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dateHeader,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF666666),
            ),
            modifier = Modifier
                .background(
                    color = Color(0xFFF5F5F5),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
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
    val backgroundColor = if (isFromMe) Color(0xFFD0FECF) else Color(0xFFF4F4F4)
    // textColor không còn cần thiết vì đã xử lý trong Text component
    
    // State for long press feedback
    var isLongPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    // Animation cho selection mode - đẩy tin nhắn gửi sang trái
    val messageOffset by animateFloatAsState(
        targetValue = if (isFromMe && isSelectionMode) -30f else 0f, // Tăng từ -25dp lên -40dp
        animationSpec = tween(durationMillis = 300),
        label = "messageOffset"
    )

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.8f) // Giới hạn chiều rộng tối đa 80%
                    .offset(x = messageOffset.dp) // Animation đẩy tin nhắn gửi sang trái
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                // Long press enters selection mode
                                isLongPressed = true
                                onLongClick()
                                // Reset long press state after a delay
                                scope.launch {
                                    delay(200)
                                    isLongPressed = false
                                }
                            },
                            onTap = {
                                // Normal tap does nothing (as requested)
                                // This prevents normal click behavior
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
                        .background(
                            if (isLongPressed) {
                                // Subtle visual feedback for long press
                                if (isFromMe) Color(0xFFC8E6C9) else Color(0xFFF0F0F0)
                            } else {
                                backgroundColor
                            }
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = message.content,
                        color = if (message.isRead) Color.Black.copy(alpha = 0.7f) else Color.Black,
                        fontFamily = fzPoppins,
                        fontSize = 14.sp,
                        fontWeight = if (message.isRead) FontWeight.Normal else FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isFromMe) {
                        Icon(
                            painter = painterResource(id = com.f19.resource.R.drawable.ic_success),
                            contentDescription = "Đã gửi",
                            tint = Color(0xFF24A85D), // Màu xanh lá
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    

                    
                    Icon(
                        painter = painterResource(
                            id = when (message.simSlot) {
                                1 -> com.f19.resource.R.drawable.ic_simcard_1
                                2 -> com.f19.resource.R.drawable.ic_simcard_2
                                else -> com.f19.resource.R.drawable.ic_simcard_1
                            }
                        ),
                        contentDescription = "SIM ${message.simSlot}",
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(12.dp)
                    )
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

        // Checkbox ở vị trí cố định bên phải cho tất cả tin nhắn (giống message app)
        if (isSelectionMode) {
            Icon(
                painter = if (isSelected) painterResource(com.f19.resource.R.drawable.ic_select) else painterResource(com.f19.resource.R.drawable.ic_deselect),
                contentDescription = if (isSelected) "Chọn tin nhắn" else "Bỏ chọn tin nhắn",
                tint = if (isSelected) Color(0xFF24A85D) else Color.Black,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(20.dp)
                    .clickable {
                        onSelectionChange?.invoke(!isSelected)
                    }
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
    onScheduleClick: () -> Unit,
    showEmojiPicker: Boolean,
    onEmojiPickerToggle: () -> Unit,
    onEmojiSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp)
            .padding(
                bottom = (androidx.compose.foundation.layout.WindowInsets.ime
                    .asPaddingValues()
                    .calculateBottomPadding() - DeviceUtils.navigationBarHeight()).coerceAtLeast(0.dp) // Trừ đi 80dp (khoảng bottom nav) để chỉ đẩy lên vừa đủ
            )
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

        // Input area - giống ChatScreen với focusable để bàn phím tự động hiện
        OutlinedTextField(
            value = messageText,
            onValueChange = onMessageTextChange,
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
            singleLine = true, // Giới hạn 1 dòng để tránh mở rộng quá cao
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                imeAction = androidx.compose.ui.text.input.ImeAction.Send
            ),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                onSend = { onSendClick() }
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom row with icons - giống MessageScreen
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
                // SMS indicator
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
                
                // Chat indicator (disabled)
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = {
                            // TODO: Implement chat functionality
                        }), 
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Chat",
                        tint = Color(0xFFEDEDED),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // SIM indicator
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            // TODO: Implement SIM selection
                        }, 
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SimCard,
                        contentDescription = "SIM",
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Emoji picker toggle
                Icon(
                    imageVector = Icons.Default.EmojiEmotions,
                    contentDescription = "Emoji",
                    tint = Color(0xFF9E9E9E),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { 
                            onEmojiPickerToggle()
                        }
                )
                
                // Attachment picker toggle
                Icon(
                    imageVector = Icons.Default.AttachFile,
                    contentDescription = "Đính kèm",
                    tint = Color(0xFF9E9E9E),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            onAttachmentClick()
                        }
                )
                
                // Location
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Vị trí",
                    tint = Color(0xFF9E9E9E),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            // TODO: Implement location sharing
                        }
                )
                
                // Send button - giống ChatScreen
                IconButton(
                    onClick = onSendClick,
                    enabled = messageText.isNotEmpty(),
                    modifier = Modifier.size(38.dp)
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
        
        // Emoji picker
        if (showEmojiPicker) {
            EmojiPicker(
                onEmojiSelected = onEmojiSelected,
                onDismiss = {
                    onEmojiPickerToggle()
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageTopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit
) {
    Surface(
        color = Color.White,
        tonalElevation = 0.dp,           // tắt tonal để chỉ thấy bóng
        shadowElevation = 12.dp,         // tăng bóng một chút
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(1f)
    ) {
        TopAppBar(
            title = title,
            navigationIcon = navigationIcon,
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White,
                titleContentColor = Color.White
            )
        )
    }
}

private fun formatMessageTime(timestamp: Long): String {
    val date = Date(timestamp * 1000)
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(date)
}

// Helper function to convert subscriptionId to simSlot (1 or 2)
// Sử dụng logic đơn giản vì ViewModel đã xử lý phức tạp
private fun getSimSlotFromSubscriptionId(subscriptionId: Int): Int {
    return when {
        subscriptionId > 0 -> 1  // Positive subscriptionId -> SIM 1
        subscriptionId == 0 -> 1  // subscriptionId = 0 -> SIM 1 (default)
        subscriptionId == -1 -> 1 // subscriptionId = -1 (default/unknown) -> SIM 1
        subscriptionId < -1 -> 2  // Negative subscriptionId < -1 -> SIM 2
        else -> 1 // Fallback to SIM 1
    }
}
