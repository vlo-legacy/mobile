package com.f19.chat.chat.view

import android.annotation.SuppressLint
import android.content.Intent
import android.widget.Toast
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.chat.viewmodel.ChatViewModel
import com.f19.chat.chat.state.ChatState
import com.f19.chat.chat.event.ChatEvent
import com.f19.designsystem.components.dilog.LDialog
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import com.f19.chat.R as ChatR
import fzPoppins
import kotlinx.coroutines.launch
import androidx.emoji2.text.EmojiCompat
import androidx.emoji2.text.EmojiCompat.InitCallback
import androidx.emoji2.text.FontRequestEmojiCompatConfig
import androidx.core.provider.FontRequest
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowBack
import com.f19.common.utils.formatDateSeparator
import com.f19.common.utils.ShortCodeUtils
import com.f19.common.utils.getContactNameFromPhoneNumber
import com.f19.common.Events
import com.f19.common.BlockedNumbersManager
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import com.f19.chat.message.activity.LocationActivity
import com.f19.common.utils.isDefaultSmsApp
import androidx.core.net.toUri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelectAll

@SuppressLint("StateFlowValueCalledInComposition")
@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    navController: NavController, 
    threadId: String, 
    threadTitle: String? = null,
    threadText: String? = null,
    threadNumber: String? = null,
    searchedMessageId: Long? = null,
    isRecycleBin: Boolean = false,
    isLaunchedFromShortcut: Boolean = false,
    viewModel: ChatViewModel = hiltViewModel(), 
    isFromDeepLink: Boolean = false, 
    isFromNotification: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    
    var showFab by remember { mutableStateOf(false) }
    var showDropdownMenu by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showAttachmentPicker by remember { mutableStateOf(false) }
    var showAudioRecordingOptions by remember { mutableStateOf(false) }
    var showBlockNumberDialog by remember { mutableStateOf(false) }
    var showUnblockNumberDialog by remember { mutableStateOf(false) }
    var isNumberBlocked by remember { mutableStateOf(false) }
    var shortCodeMessage by remember { mutableStateOf<String?>(null) }
    var messageText by remember { mutableStateOf("") }
    
    val state by viewModel.state.collectAsState()
    
    // Set initial data when screen is created
    LaunchedEffect(Unit) {
        viewModel.onEvent(ChatEvent.SetInitialData(
            threadTitle = threadTitle,
            threadText = threadText,
            threadNumber = threadNumber,
            searchedMessageId = searchedMessageId,
            isRecycleBin = isRecycleBin,
            isLaunchedFromShortcut = isLaunchedFromShortcut
        ))
    }
    
    // Load messages when screen is created
    LaunchedEffect(Unit) {
        viewModel.onEvent(ChatEvent.LoadMessages(
            threadId = threadId,
            threadTitle = threadTitle,
            threadText = threadText,
            threadNumber = threadNumber,
            searchedMessageId = searchedMessageId,
            isRecycleBin = isRecycleBin,
            isLaunchedFromShortcut = isLaunchedFromShortcut
        ))
    }
    
    // Set initial position ở cuối danh sách khi load messages lần đầu - giống message2/
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            // Giống message2/: set vị trí ban đầu ở cuối, không có animation
            val lastPosition = state.messages.size - 1
            listState.scrollToItem(lastPosition)
            android.util.Log.d("ChatScreen", "Set initial position at bottom: position $lastPosition (no animation)")
        }
    }
    
    // Animation cho tin nhắn mới - giống message2/ (push up effect)
    LaunchedEffect(state.messages.size) {
        if (state.messages.size > 1) { // Chỉ khi có tin nhắn mới thêm vào
            val lastPosition = state.messages.size - 1
            // Giống message2/: animation mượt mà với push up effect
            // Tin nhắn mới xuất hiện ở cuối, đẩy các tin nhắn cũ lên trên
            listState.animateScrollToItem(lastPosition, scrollOffset = 0)
            android.util.Log.d("ChatScreen", "New message animation: push up effect to position $lastPosition")
        }
    }
    
    // Scroll to bottom khi cần thiết (từ ViewModel) - giống message2/
    LaunchedEffect(state.shouldScrollToBottom) {
        if (state.shouldScrollToBottom && state.messages.isNotEmpty()) {
            val lastPosition = state.messages.size - 1
            // Giống message2/: có animation mượt mà khi scroll xuống cuối
            listState.animateScrollToItem(lastPosition)
            android.util.Log.d("ChatScreen", "ViewModel requested scroll to bottom: position $lastPosition (with animation)")
        }
    }
    
    // Scroll to searched message if exists - giống message2/
    LaunchedEffect(state.searchedMessageId) {
        state.searchedMessageId?.let { messageId ->
            val messageIndex = state.messages.indexOfFirst { it.id == messageId }
            if (messageIndex != -1) {
                // Giống message2/: có animation mượt mà khi scroll đến tin nhắn được tìm
                listState.animateScrollToItem(messageIndex)
                android.util.Log.d("ChatScreen", "Scroll to searched message: position $messageIndex (with animation)")
            }
        }
    }

    Scaffold(
        topBar = {
            if (state.isSelectionMode) {
                // Selection mode top bar - giống message/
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
                            onClick = { viewModel.onEvent(ChatEvent.ToggleSelectionMode) }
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
                            onClick = { viewModel.onEvent(ChatEvent.SelectAllMessages) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.SelectAll,
                                contentDescription = "Chọn tất cả",
                                tint = Color.Black
                            )
                        }
                        
                        // Deselect all button
                        IconButton(
                            onClick = { viewModel.onEvent(ChatEvent.DeselectAllMessages) }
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
                                    viewModel.onEvent(ChatEvent.DeleteMessage(messageId))
                                }
                                viewModel.onEvent(ChatEvent.ToggleSelectionMode)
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
                // Normal top bar - giống message/
                TopAppBar(
                    title = {
                        Text(
                            text = state.conversationTitle ?: threadTitle ?: "Tin nhắn",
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
                            onClick = { viewModel.onEvent(ChatEvent.RefreshMessages) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Làm mới",
                                tint = Color.Black
                            )
                        }
                        
                        // Permission status button
                        IconButton(
                            onClick = { viewModel.onEvent(ChatEvent.UpdatePermissionStatus) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Trạng thái quyền",
                                tint = Color.Black
                            )
                        }
                        
                        // Selection mode button
                        IconButton(
                            onClick = { viewModel.onEvent(ChatEvent.ToggleSelectionMode) }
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
                                        // TODO: Show rename dialog
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Chặn số") },
                                    onClick = {
                                        showMenu = false
                                        showBlockNumberDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Xóa cuộc trò chuyện") },
                                    onClick = {
                                        showMenu = false
                                        // TODO: Show delete dialog
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Kiểm tra SMS mặc định") },
                                    onClick = {
                                        showMenu = false
                                        viewModel.onEvent(ChatEvent.CheckDefaultSmsApp)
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
                // Danh sách tin nhắn - giống message2/ với animation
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
                        // Animation cho tin nhắn mới - mượt mà như message2/ với stagger effect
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
                            ChatMessageItem(
                                message = message,
                                isFromMe = message.isFromMe,
                                onLongClick = {
                                    // TODO: Show message options
                                },
                                isSelectionMode = state.isSelectionMode,
                                isSelected = state.selectedMessages.contains(message.id),
                                onSelectionChange = { isSelected ->
                                    if (isSelected) {
                                        viewModel.onEvent(ChatEvent.SelectMessage(message.id))
                                    } else {
                                        viewModel.onEvent(ChatEvent.DeselectMessage(message.id))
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
                
                // Khu vực nhập tin nhắn - giống message/ với đầy đủ tính năng
                ChatMessageInputArea(
                    messageText = messageText,
                    onMessageTextChange = { 
                        messageText = it
                        viewModel.onEvent(ChatEvent.UpdateMessageText(it))
                    },
                    onSendClick = {
                        if (messageText.isNotEmpty()) {
                            viewModel.onEvent(ChatEvent.SendMessage(messageText, state.threadId.toString()))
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
                        showAttachmentPicker = !showAttachmentPicker
                    },
                    isAttachmentPickerVisible = showAttachmentPicker,
                    onImagePickerClick = { /* TODO: Implement image picker */ },
                    onCameraClick = { /* TODO: Implement camera */ },
                    onFilePickerClick = { /* TODO: Implement file picker */ },
                    onContactPickerClick = { /* TODO: Implement contact picker */ },
                    onScheduleClick = { /* TODO: Implement schedule */ },
                    onEmojiClick = {
                        showEmojiPicker = !showEmojiPicker
                    },
                    showEmojiPicker = showEmojiPicker,
                    phoneNumber = state.phoneNumber,
                    isNonReplyableShortCode = state.isNonReplyableShortCode,
                    shortCodeMessage = state.shortCodeMessage
                )
            }
        }
    }
    
    // Dialogs - giống message/
    if (showBlockNumberDialog) {
        BlockNumberDialog(
            onDismiss = { showBlockNumberDialog = false },
            onConfirm = {
                viewModel.onEvent(ChatEvent.BlockNumber(state.participants.firstOrNull()))
                showBlockNumberDialog = false
            }
        )
    }
    
    if (showUnblockNumberDialog) {
        UnblockNumberDialog(
            onDismiss = { showUnblockNumberDialog = false },
            onConfirm = {
                // TODO: Implement unblock number
                showUnblockNumberDialog = false
            }
        )
    }
}

@Composable
fun ChatMessageItem(
    message: com.f19.chat.chat.model.ChatMessage,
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

        // Message bubble
        Box(
            modifier = Modifier
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isFromMe) 4.dp else 16.dp,
                        bottomEnd = if (isFromMe) 16.dp else 4.dp
                    )
                )
                .padding(12.dp)
                .clickable { onLongClick() }
        ) {
            Text(
                text = message.content,
                color = textColor,
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun ChatMessageInputArea(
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
    onEmojiClick: () -> Unit,
    showEmojiPicker: Boolean,
    phoneNumber: String?,
    isNonReplyableShortCode: Boolean,
    shortCodeMessage: String?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // Short code warning - giống message/
        if (isNonReplyableShortCode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                                            Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
//                                    Toast.makeText(context, "Chức năng báo cáo đang xây dựng", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_spam),
                                contentDescription = "Báo cáo",
                                tint = Color(0xFFE53E3E),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Báo cáo",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(500),
                                    color = Color(0xFFE53E3E)
                                )
                            )
                        }
                        
                        // Nút "Xem hồ sơ"
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
//                                    Toast.makeText(context, "Chức năng xem hồ sơ đang xây dựng", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_view_profile),
                                contentDescription = "Xem hồ sơ",
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Xem hồ sơ",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(500),
                                    color = Color(0xFF2196F3)
                                )
                            )
                        }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Thông báo "Không hỗ trợ tính năng trả lời"
                Text(
                    text = "Không hỗ trợ tính năng trả lời cho người gửi này",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF9E9E9E),
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // Luôn hiển thị input field bình thường
            OutlinedTextField(
                value = messageText,
                onValueChange = { newText ->
                    // Process text with EmojiCompat to ensure proper emoji handling
                    val processedText = try {
                        EmojiCompat.get().process(newText).toString()
                    } catch (e: Exception) {
                        newText
                    }
                    onMessageTextChange(processedText)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(51.dp),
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
                // Add support for emoji rendering
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333)
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Emoji keyboard hiển thị inline
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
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
                            painter = painterResource(id = R.drawable.ic_sms),
                            contentDescription = "SMS",
                            tint = Color(0xFF24A85D),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "SMS", style = TextStyle(
                                fontSize = 5.25.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color(0xFFFFFFFF),
                            )
                        )
                    }
                    
                    // Emoji button
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onEmojiClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_face),
                            contentDescription = "Emoji",
                            tint = Color(0xFF24A85D),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    // Attachment button
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onAttachmentClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_tag),
                            contentDescription = "Đính kèm",
                            tint = Color(0xFF24A85D),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                // Send button
                Button(
                    onClick = onSendClick,
                    enabled = messageText.isNotEmpty(),
                    modifier = Modifier.height(32.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (messageText.isNotEmpty()) Color(0xFF24A85D) else Color(0xFFCCCCCC)
                    )
                ) {
                    Text(
                        text = "Gửi",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500)
                    )
                }
            }
        }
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
fun UnblockNumberDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    LDialog(
        titleText = "Bỏ chặn số",
        descriptionText = "Bạn có muốn bỏ chặn số điện thoại này không?",
        confirmText = "Bỏ chặn",
        dismissText = "Hủy",
        onDismiss = onDismiss,
        onConfirm = onConfirm
    )
}
