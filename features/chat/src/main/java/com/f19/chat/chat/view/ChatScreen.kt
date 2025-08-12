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
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Send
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

// Helper function để format timestamp - giống message/
private fun formatTimestamp(timestamp: Long): String {
    val currentTime = System.currentTimeMillis()
    val messageTime = timestamp
    val diff = currentTime - messageTime
    
    return when {
        diff < 60 * 1000 -> "Vừa xong" // < 1 phút
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} phút trước" // < 1 giờ
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} giờ trước" // < 1 ngày
        else -> {
            val date = java.util.Date(messageTime)
            val formatter = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            formatter.format(date)
        }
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
    val backgroundColor = if (isFromMe) Color(0xFFDCF8C6) else Color.White
    val textColor = if (isFromMe) Color.Black else Color.Black
    
    // Selection background
    val selectionBackground = if (isSelectionMode && isSelected) {
        Color(0xFFE3F2FD) // Light blue background when selected
    } else {
        Color.Transparent
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(selectionBackground)
            .padding(vertical = 4.dp, horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.Top
            ) {
                // Checkbox for selection mode - giống message/
                if (isSelectionMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = onSelectionChange,
                        modifier = Modifier.padding(end = 8.dp),
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF2196F3),
                            uncheckedColor = Color(0xFF9E9E9E)
                        )
                    )
                }

                // Message bubble - giống message/ với thiết kế đẹp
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
                        .shadow(
                            elevation = 2.dp,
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
                        fontWeight = FontWeight.Normal,
                        lineHeight = 20.sp
                    )
                }
            }
            
            // Timestamp và status - giống message/ với thiết kế đẹp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Timestamp với icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Thời gian",
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = formatTimestamp(message.timestamp),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF9E9E9E)
                        )
                    )
                }
                
                // Status indicators (chỉ cho tin nhắn gửi) - giống message/
                if (isFromMe) {
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Read status với animation
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (message.isRead) {
                            // Double check mark - đã đọc
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Đã đọc",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(14.dp)
                            )
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Đã đọc",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            // Single check mark - đã gửi
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Đã gửi",
                                tint = Color(0xFF9E9E9E),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SelectionActionItem(
    icon: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            tint = Color(0xFF2196F3),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF2196F3)
            )
        )
    }
}

@Composable
fun BlockNumberDialog(
    isBlocking: Boolean,
    phoneNumber: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = if (isBlocking) "Chặn số" else "Bỏ chặn số",
                fontFamily = fzPoppins,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = { 
            Text(
                text = if (isBlocking) 
                    "Bạn có muốn chặn số điện thoại $phoneNumber không?" 
                else 
                    "Bạn có muốn bỏ chặn số điện thoại $phoneNumber không?",
                fontFamily = fzPoppins,
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBlocking) Color(0xFFE53E3E) else Color(0xFF2196F3)
                )
            ) {
                Text(
                    text = if (isBlocking) "Chặn" else "Bỏ chặn",
                    fontFamily = fzPoppins
                )
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9E9E9E)
                )
            ) {
                Text(
                    text = "Hủy",
                    fontFamily = fzPoppins
                )
            }
        }
    )
}

@Composable
fun AudioRecordingOptions(
    onDismiss: () -> Unit,
    onVoiceRecord: () -> Unit,
    onAudioFile: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = "Ghi âm",
                fontFamily = fzPoppins,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = { 
            Text(
                text = "Chọn cách ghi âm",
                fontFamily = fzPoppins,
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Column {
                Button(
                    onClick = onVoiceRecord,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ghi âm trực tiếp",
                        fontFamily = fzPoppins
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onAudioFile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Chọn file âm thanh",
                        fontFamily = fzPoppins
                    )
                }
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9E9E9E)
                )
            ) {
                Text(
                    text = "Hủy",
                    fontFamily = fzPoppins
                )
            }
        }
    )
}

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
    var isScreenVisible by remember { mutableStateOf(true) }
    var isDefaultSms by remember { mutableStateOf(isDefaultSmsApp(context)) }
    val focusManager = LocalFocusManager.current
    val activity = remember { context as? androidx.activity.ComponentActivity }
    
    val state by viewModel.state.collectAsState()
    
    // Logic để hiển thị FAB khi scroll lên - giống message/
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }.collect { layoutInfo ->
            val totalItems = state.messages.size
            val visibleItems = layoutInfo.visibleItemsInfo
            val lastVisibleItem = visibleItems.lastOrNull()
            showFab = totalItems > 0 && (lastVisibleItem?.index ?: -1) < totalItems - 1
        }
    }
    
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
    
    // ===== CHỈ GIỮ LẠI 3 TÍNH NĂNG SCROLL TỪ @message2/ =====
    
    // 1. Ban đầu vào ở vị trí tin nhắn cuối cùng - giống message2/
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            // Giống message2/: set vị trí ban đầu ở cuối, không có animation
            val lastPosition = state.messages.size - 1
            listState.scrollToItem(lastPosition)
            android.util.Log.d("ChatScreen", "Set initial position at bottom: position $lastPosition (no animation)")
        }
    }
    
    // 2. Animation khi có tin nhắn mới với push up effect - giống message2/
    LaunchedEffect(state.messages.size) {
        if (state.messages.size > 1) { // Chỉ khi có tin nhắn mới thêm vào
            val lastPosition = state.messages.size - 1
            // Giống message2/: animation mượt mà với push up effect
            // Tin nhắn mới xuất hiện ở cuối, đẩy các tin nhắn cũ lên trên
            listState.animateScrollToItem(lastPosition, scrollOffset = 0)
            android.util.Log.d("ChatScreen", "New message animation: push up effect to position $lastPosition")
        }
    }
    
    // 3. Scroll to bottom với animation khi cần thiết - giống message2/
    LaunchedEffect(state.shouldScrollToBottom) {
        if (state.shouldScrollToBottom && state.messages.isNotEmpty()) {
            val lastPosition = state.messages.size - 1
            // Giống message2/: có animation mượt mà khi scroll xuống cuối
            listState.animateScrollToItem(lastPosition)
            android.util.Log.d("ChatScreen", "ViewModel requested scroll to bottom: position $lastPosition (with animation)")
            
            // Reset shouldScrollToBottom sau khi scroll xong
            viewModel.resetScrollToBottom()
        }
    }
    
    // ===== HẾT PHẦN SCROLL TỪ @message2/ =====
    
    // Không cần register EventBus riêng vì ViewModel đã handle RefreshMessages event
    // ViewModel sẽ tự động refresh messages khi có SMS mới từ ChatSmsReceiver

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
                        val contactDisplayName = state.conversationTitle
                        val phoneNumber = state.phoneNumber
                        val contactName = phoneNumber?.let { number ->
                            if (number != "Đang tải..." && number.isNotEmpty()) {
                                getContactNameFromPhoneNumber(context, number)
                            } else null
                        }
                        Text(
                            text = contactName ?: contactDisplayName ?: phoneNumber ?: "Đang tải...",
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
                        IconButton(onClick = {
                            if (isFromDeepLink || isFromNotification) {
                                // Khi mở từ deep link (SMS) hoặc notification, điều hướng về MainActivity
                                android.util.Log.d("ChatScreen", "Navigating to MainActivity from deep link/notification")
                                try {
                                    val intent = Intent(context, Class.forName("com.f19.truecaller.MainActivity"))
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                } catch (e: ClassNotFoundException) {
                                    // Fallback: sử dụng Intent với action MAIN
                                    val intent = Intent(Intent.ACTION_MAIN)
                                    intent.addCategory(Intent.CATEGORY_LAUNCHER)
                                    intent.setPackage(context.packageName)
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                }
                                activity?.finish()
                            } else if (navController.previousBackStackEntry != null) {
                                navController.popBackStack()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại"
                            )
                        }
                    },
                    actions = {
                        val phoneNumber = state.phoneNumber
                        val isNonReplyableShortCode = phoneNumber?.let { number ->
                            if (number != "Đang tải...") {
                                if (shortCodeMessage == null) {
                                    shortCodeMessage = ShortCodeUtils.getShortCodeMessage(number)
                                }
                                shortCodeMessage != null && !ShortCodeUtils.canReplyToShortCode(number)
                            } else {
                                false
                            }
                        } ?: false
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isNonReplyableShortCode) {
                                IconButton(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(24.dp),
                                    onClick = {
                                        if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                            val callIntent = Intent(Intent.ACTION_CALL).apply {
                                                data = "tel:$phoneNumber".toUri()
                                            }
                                            try {
                                                context.startActivity(callIntent)
                                                android.util.Log.d("ChatTopBar", "Initiating call to: $phoneNumber")
                                            } catch (e: Exception) {
                                                android.util.Log.e("ChatTopBar", "Error initiating call: ${e.message}")
                                                Toast.makeText(
                                                    context,
                                                    "Không thể thực hiện cuộc gọi. Vui lòng thử lại!",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Không tìm thấy số điện thoại để gọi",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_call_message),
                                        contentDescription = "Video call",
                                        tint = Color.Black
                                    )
                                }
                                IconButton(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(24.dp),
                                    onClick = {
                                        if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                            val callIntent = Intent(Intent.ACTION_CALL).apply {
                                                data = "tel:$phoneNumber".toUri()
                                            }
                                            try {
                                                context.startActivity(callIntent)
                                                android.util.Log.d("ChatTopBar", "Initiating voice call to: $phoneNumber")
                                            } catch (e: Exception) {
                                                android.util.Log.e("ChatTopBar", "Error initiating voice call: ${e.message}")
                                                Toast.makeText(
                                                    context,
                                                    "Không thể thực hiện cuộc gọi. Vui lòng thử lại!",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Không tìm thấy số điện thoại để gọi",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_message_song),
                                        contentDescription = "Voice call",
                                        tint = Color.Black
                                    )
                                }
                            }
                            Box {
                                IconButton(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .size(24.dp),
                                    onClick = {
                                        showDropdownMenu = true
                                    }) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_pagination),
                                        contentDescription = "More options",
                                        tint = Color.Black
                                    )
                                }
                                DropdownMenu(
                                    expanded = showDropdownMenu,
                                    onDismissRequest = { showDropdownMenu = false },
                                    containerColor = Color.White
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Chặn số") },
                                        onClick = {
                                            showDropdownMenu = false
                                            if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                                if (isNumberBlocked) {
                                                    showUnblockNumberDialog = true
                                                } else {
                                                    showBlockNumberDialog = true
                                                }
                                            }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Bỏ chặn số") },
                                        onClick = {
                                            showDropdownMenu = false
                                            if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                                showUnblockNumberDialog = true
                                            }
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White, titleContentColor = Color.White
                    )
                )
            }
        },
        floatingActionButton = {
            if (showFab && state.messages.isNotEmpty()) { // Chỉ hiển thị FAB khi cuộn lên và không thấy tin nhắn cuối
                FloatingActionButton(
                    onClick = {
                        scope.launch {
                            listState.animateScrollToItem(state.messages.size - 1) // Cuộn đến tin nhắn cuối
                        }
                    },
                    modifier = Modifier
                        .padding(bottom = DeviceUtils.navigationBarHeight() + 70.dp) // Padding từ cạnh dưới
                        .size(24.dp),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp), // Đặt elevation = 0.dp để loại bỏ bóng
                    containerColor = Color.Transparent, // Màu trong suốt
                    content = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_arrow_up_circle),
                            contentDescription = "Scroll to bottom",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                    })
            }
        }
    ) { paddingValues ->
        val threadIdLong = threadId.toLongOrNull() ?: 0L
        
        // Thêm shadow ở phía trên của LazyColumn
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.3.dp) // Chiều cao nhỏ để chỉ tạo bóng phía trên
                .shadow(
                    elevation = 0.3.dp, shape = RoundedCornerShape(
                        topStart = 0.dp, topEnd = 0.dp, bottomEnd = 0.dp, bottomStart = 0.dp
                    ), clip = false // Cho phép bóng lan ra phía trên
                )
        ) {
            Spacer(modifier = Modifier.height(2.dp))
        }

        // Thêm Box với pointerInput để detect tap outside
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            // Mất focus khi ấn ra ngoài TextField
                            focusManager.clearFocus()
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding(), // Thêm imePadding để tránh bị che bởi bàn phím
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // PHẦN 1: Danh sách tin nhắn hoặc EmptyMessageState
                Box(modifier = Modifier.weight(1f)) {
                    if (state.messages.isEmpty()) {
                        // Empty state khi không có tin nhắn nào
                        val contactDisplayName = state.conversationTitle
                        Text(
                            text = "Không có tin nhắn nào",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray,
                            fontFamily = fzPoppins
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            // Group messages by date
                            val groupedMessages = state.messages.groupBy { message ->
                                val calendar = java.util.Calendar.getInstance().apply {
                                    timeInMillis = message.timestamp
                                }
                                "${calendar.get(java.util.Calendar.YEAR)}-${calendar.get(java.util.Calendar.DAY_OF_YEAR)}"
                            }

                            groupedMessages.forEach { (dateKey, messagesInDay) ->
                                // Add date separator
                                item(key = "date_$dateKey") {
                                    Text(
                                        text = formatDateSeparator(messagesInDay.first().timestamp),
                                        modifier = Modifier.padding(16.dp),
                                        color = Color.Gray,
                                        fontFamily = fzPoppins
                                    )
                                }

                                // Add messages for this day
                                items(messagesInDay, key = { it.id }) { message ->
                                    ChatMessageItem(
                                        message = message,
                                        isFromMe = message.isFromMe,
                                        onLongClick = {
                                            if (!state.isSelectionMode) {
                                                viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                                viewModel.onEvent(ChatEvent.SelectMessage(message.id))
                                            }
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
                        }
                    }
                }

                // PHẦN 2: Input field (luôn luôn hiển thị)
                // Hiển thị UI khác nhau tùy vào chế độ selection
                if (state.isSelectionMode) {
                    // UI cho chế độ selection
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.3.dp)
                            .shadow(
                                elevation = 0.3.dp, shape = RoundedCornerShape(0.dp), clip = false
                            )
                    ) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Bottom actions cho selection mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.selectedMessages.size == 1) {
                            // Khi chọn 1 tin nhắn: Sao chép, Xoá, Chia sẻ, Chuyển tiếp, Thêm (mỗi item chiếm 1/5 chiều rộng)
                            SelectionActionItem(
                                icon = R.drawable.ic_copy_message,
                                label = "Sao chép",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // Copy to clipboard
                                    val selectedMessage = state.messages.find { it.id in state.selectedMessages }
                                    selectedMessage?.let { message ->
                                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        val clip = android.content.ClipData.newPlainText("message", message.content)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Đã sao vào bộ nhớ tạm", Toast.LENGTH_SHORT).show()
                                    }
                                    viewModel.onEvent(ChatEvent.DeselectAllMessages)
                                    viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_remove_2,
                                label = "Xoá",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // TODO: Show delete confirmation dialog
                                    state.selectedMessages.forEach { messageId ->
                                        viewModel.onEvent(ChatEvent.DeleteMessage(messageId))
                                    }
                                    viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_share,
                                label = "Chia sẻ",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val selectedMessage = state.messages.find { it.id in state.selectedMessages }
                                    selectedMessage?.let { message ->
                                        val shareIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, message.content)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ tin nhắn"))
                                    }
                                    viewModel.onEvent(ChatEvent.DeselectAllMessages)
                                    viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_forward_mesage,
                                label = "Chuyển tiếp",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    Toast.makeText(context, "Chức năng chuyển tiếp đang xây dựng", Toast.LENGTH_SHORT).show()
                                    viewModel.onEvent(ChatEvent.DeselectAllMessages)
                                    viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_pagination,
                                label = "Thêm",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    Toast.makeText(context, "Chức năng thêm đang xây dựng", Toast.LENGTH_SHORT).show()
                                    viewModel.onEvent(ChatEvent.DeselectAllMessages)
                                    viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                })
                        } else {
                            // Khi chọn nhiều tin nhắn: chỉ Xoá và Chuyển tiếp (mỗi item chiếm 1/2 chiều rộng)
                            SelectionActionItem(
                                icon = R.drawable.ic_remove_2,
                                label = "Xoá",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // TODO: Show delete confirmation dialog
                                    state.selectedMessages.forEach { messageId ->
                                        viewModel.onEvent(ChatEvent.DeleteMessage(messageId))
                                    }
                                    viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_forward_mesage,
                                label = "Chuyển tiếp",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    Toast.makeText(context, "Chức năng chuyển tiếp đang xây dựng", Toast.LENGTH_SHORT).show()
                                    viewModel.onEvent(ChatEvent.DeselectAllMessages)
                                    viewModel.onEvent(ChatEvent.ToggleSelectionMode)
                                })
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    // UI bình thường cho việc gửi tin nhắn
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.3.dp)
                            .shadow(
                                elevation = 0.3.dp, shape = RoundedCornerShape(
                                    topStart = 0.dp,
                                    topEnd = 0.dp,
                                    bottomEnd = 0.dp,
                                    bottomStart = 0.dp
                                ), clip = false
                            )
                    ) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    val phoneNumber = state.phoneNumber
                    val isNonReplyableShortCode = phoneNumber?.let { number ->
                        if (number != "Đang tải...") {
                            if (shortCodeMessage == null) {
                                shortCodeMessage = ShortCodeUtils.getShortCodeMessage(number)
                            }
                            val result = shortCodeMessage != null && !ShortCodeUtils.canReplyToShortCode(number)
                            result
                        } else {
                            false
                        }
                    } ?: false

                    if (isNonReplyableShortCode) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            Toast.makeText(context, "Chức năng báo cáo đang xây dựng", Toast.LENGTH_SHORT).show()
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
                                            Toast.makeText(context, "Chức năng xem hồ sơ đang xây dựng", Toast.LENGTH_SHORT).show()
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
                        var messageText by remember { mutableStateOf("") }
                        
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { newText ->
                                // Process text with EmojiCompat to ensure proper emoji handling
                                messageText = try {
                                    EmojiCompat.get().process(newText).toString()
                                } catch (e: Exception) {
                                    newText
                                }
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
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable(onClick = {
                                            Toast.makeText(context, "Chức năng đang xây dựng", Toast.LENGTH_SHORT).show()
                                        }), contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_chat),
                                        contentDescription = "Chat",
                                        tint = Color(0xFFEDEDED),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Chat", style = TextStyle(
                                            fontSize = 5.25.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(600),
                                            color = Color(0xFF8E8E93),
                                        )
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // Emoji icon with state to toggle emoji picker
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_face),
                                    contentDescription = "Emoji",
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { 
                                            // Toggle emoji picker visibility
                                            showEmojiPicker = !showEmojiPicker 
                                        }
                                )
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_tag),
                                    contentDescription = "Đính kèm",
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable {
                                            showAttachmentPicker = true
                                        }
                                )
                                Icon(
                                    painter = painterResource(id = ChatR.drawable.ic_location),
                                    contentDescription = "Vị trí",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable {
                                            // Launch LocationActivity for result
                                            val intent = Intent(context, LocationActivity::class.java)
                                            // TODO: Implement location launcher
                                        }
                                )
                                IconButton(
                                    onClick = {
                                        if (messageText.isNotBlank()) {
                                            if (!isDefaultSms) {
                                                // Hiển thị thông báo yêu cầu đặt làm SMS mặc định
                                                Toast.makeText(
                                                    context,
                                                    "Vui lòng đặt làm SMS mặc định để gửi tin nhắn",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            } else {
                                                // TODO: Implement send message
                                                viewModel.onEvent(ChatEvent.SendMessage(messageText, threadId))
                                                messageText = ""
                                            }
                                        }
                                    }, 
                                    enabled = messageText.isNotBlank() && 
                                        (shortCodeMessage == null || phoneNumber?.let { ShortCodeUtils.canReplyToShortCode(it) } ?: true)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(
                                                color = when {
                                                    !messageText.isNotBlank() -> Color.Gray
                                                    shortCodeMessage != null && phoneNumber?.let { !ShortCodeUtils.canReplyToShortCode(it) } == true -> Color(0xFFE53E3E) // Màu đỏ cho short code không thể trả lời
                                                    else -> Color(0xFF24A85D) // Màu xanh bình thường
                                                }, 
                                                shape = CircleShape
                                            ), 
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_send_mess),
                                            contentDescription = "Gửi",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Dialogs - giống message/
        if (showBlockNumberDialog) {
            val phoneNumber = state.phoneNumber ?: ""
            BlockNumberDialog(
                isBlocking = true,
                phoneNumber = phoneNumber,
                onDismiss = { showBlockNumberDialog = false },
                onConfirm = {
                    // Chặn số trong SharedPreferences database
                    scope.launch {
                        val success = BlockedNumbersManager.addBlockedNumber(context, phoneNumber, "Chặn từ ChatScreen")
                        
                        if (success) {
                            Toast.makeText(context, "Đã chặn số $phoneNumber", Toast.LENGTH_SHORT).show()
                            // Cập nhật trạng thái local
                            isNumberBlocked = true
                        } else {
                            Toast.makeText(context, "Lỗi khi chặn số $phoneNumber", Toast.LENGTH_SHORT).show()
                        }
                        
                        // Gửi event để refresh conversation list
                        EventBus.getDefault().post(Events.RefreshConversations())
                        
                        // Quay lại conversation list
                        navController.popBackStack()
                    }
                    showBlockNumberDialog = false
                }
            )
        }
        
        if (showUnblockNumberDialog) {
            val phoneNumber = state.phoneNumber ?: ""
            BlockNumberDialog(
                isBlocking = false,
                phoneNumber = phoneNumber,
                onDismiss = { showUnblockNumberDialog = false },
                onConfirm = {
                    // Bỏ chặn số trong SharedPreferences database
                    scope.launch {
                        val success = BlockedNumbersManager.removeBlockedNumber(context, phoneNumber)
                        
                        if (success) {
                            Toast.makeText(context, "Đã bỏ chặn số $phoneNumber", Toast.LENGTH_SHORT).show()
                            // Cập nhật trạng thái local
                            isNumberBlocked = false
                            
                            // Force refresh conversation list ngay lập tức
                            EventBus.getDefault().post(Events.RefreshConversations())
                            
                            // Quay lại conversation list ngay lập tức
                            navController.popBackStack()
                        } else {
                            Toast.makeText(context, "Lỗi khi bỏ chặn số $phoneNumber", Toast.LENGTH_SHORT).show()
                        }
                    }
                    showUnblockNumberDialog = false
                }
            )
        }
        
        // Audio Recording Options Dialog
        if (showAudioRecordingOptions) {
            AudioRecordingOptions(
                onDismiss = { showAudioRecordingOptions = false },
                onVoiceRecord = {
                    // Launch voice recording intent
                    val voiceIntent = Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)
                    try {
                        context.startActivity(voiceIntent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Không thể mở ghi âm", Toast.LENGTH_SHORT).show()
                    }
                },
                onAudioFile = {
                    // Launch audio file picker
                    val audioIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                        type = "audio/*"
                    }
                    try {
                        context.startActivity(audioIntent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Không thể mở chọn file âm thanh", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        val fontRequest = FontRequest(
            "com.google.android.gms.fonts",
            "com.google.android.gms",
            "Noto Color Emoji Compat",
            com.f19.designsystem.R.array.com_google_android_gms_fonts_certs
        )

        val config = FontRequestEmojiCompatConfig(context, fontRequest)
            .setReplaceAll(true)
            .registerInitCallback(object : InitCallback() {
                override fun onInitialized() {
                    android.util.Log.d("EmojiCompat", "Emoji initialization successful")
                }

                override fun onFailed(throwable: Throwable?) {
                    android.util.Log.e("EmojiCompat", "Emoji initialization failed", throwable)
                }
            })

        EmojiCompat.init(config)
    }
}
