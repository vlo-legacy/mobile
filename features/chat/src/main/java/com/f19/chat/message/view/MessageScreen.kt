package com.f19.chat.message.view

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
import com.f19.chat.message.viewmodel.MessageViewModel
import com.f19.chat.message.view.widget.MessageMultiSelectTopBar
import com.f19.chat.message.view.widget.DateSeparator
import com.f19.chat.message.view.widget.MessageDropdownMenuItems
import com.f19.chat.message.view.widget.SelectionActionItem
import com.f19.chat.message.view.widget.MessageItem
import com.f19.chat.message.view.widget.MessageDefaultSmsWarning
import com.f19.chat.message.view.widget.EmptyMessageState
import com.f19.chat.message.view.widget.AttachmentPicker
import com.f19.chat.message.view.widget.AudioRecordingOptions
import com.f19.chat.message.view.widget.EmojiPicker
import com.f19.chat.message.view.widget.BlockNumberDialog
import com.f19.designsystem.components.dilog.LDialog

import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import com.f19.chat.R as ChatR
import fzPoppins
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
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
import com.f19.common.Events
import com.f19.common.BlockedNumbersManager
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import com.f19.chat.message.activity.LocationActivity
import com.f19.common.utils.isDefaultSmsApp
import androidx.core.net.toUri
import com.f19.common.constants.Destination
import android.provider.Telephony
import android.util.Log
import com.f19.common.utils.ContactUtils.getContactNameFromPhoneNumber
import kotlin.math.max

@SuppressLint("StateFlowValueCalledInComposition")
@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MessageScreen(
    navController: NavController, threadId: String, viewModel: MessageViewModel = hiltViewModel(), isFromDeepLink: Boolean = false, isFromNotification: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var showFab by remember { mutableStateOf(false) }
    var showDropdownMenu by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showAttachmentPicker by remember { mutableStateOf(false) }
    var showAudioRecordingOptions by remember { mutableStateOf(false) }
    var showBlockNumberDialog by remember { mutableStateOf(false) }
    var showUnblockNumberDialog by remember { mutableStateOf(false) }
    var showDeleteConversationDialog by remember { mutableStateOf(false) }
    var isNumberBlocked by remember { mutableStateOf(false) }
    var shortCodeMessage by remember { mutableStateOf<String?>(null) }
    var isScreenVisible by remember { mutableStateOf(true) }
    var isLoadingMessages by remember { mutableStateOf(true) } // State để track việc loading tin nhắn
    val context = LocalContext.current
    var isDefaultSms by remember { mutableStateOf(isDefaultSmsApp(context)) }
    val focusManager = LocalFocusManager.current
    val activity = remember { context as? androidx.activity.ComponentActivity }
    val messages by viewModel.messages.collectAsState()
    val selectionMode by viewModel.selectionMode.collectAsState()
    val selectedMessages by viewModel.selectedMessages.collectAsState()
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }.collect { layoutInfo ->
                val totalItems = messages.size
                val visibleItems = layoutInfo.visibleItemsInfo
                val lastVisibleItem = visibleItems.lastOrNull()
                showFab = totalItems > 0 && (lastVisibleItem?.index ?: -1) < totalItems - 1
            }
    }

    Scaffold(topBar = {
        if (selectionMode) {
            MessageMultiSelectTopBar(
                selectedCount = selectedMessages.size,
                totalCount = messages.size,
                viewModel = viewModel,
                onDeleteClick = { })
        } else {
            TopAppBar(
                modifier = Modifier
                    .shadow(
                        elevation = 10.dp,
                        ambientColor = Color(0x1F000000),
                        spotColor = Color(0x1F000000),
                        clip = false
                    ),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.White
                ),
                title = {
                val contactDisplayName by viewModel.contactDisplayName.collectAsState()
                val phoneNumber by viewModel.phoneNumber.collectAsState()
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
            }, navigationIcon = {
                IconButton(onClick = {
                    if (isFromDeepLink || isFromNotification) {
                        // Khi mở từ deep link (SMS) hoặc notification, điều hướng về MainActivity
                        android.util.Log.d("MessageScreen", "Navigating to MainActivity from deep link/notification")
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
                        navController.navigateUp()
                    }
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại"
                    )
                }
            }, actions = {
                val phoneNumber by viewModel.phoneNumber.collectAsState()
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
                                        android.util.Log.d("MessageTopBar", "Initiating call to: $phoneNumber")
                                    } catch (e: Exception) {
                                        android.util.Log.e("MessageTopBar", "Error initiating call: ${e.message}")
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
                            MessageDropdownMenuItems(
                                onItemClick = {
                                    showDropdownMenu = false
                                    android.util.Log.d("MessageTopBar", "Menu item clicked")
                                },
                                onBlockNumber = {
                                    showDropdownMenu = false
                                    val phoneNumber = viewModel.phoneNumber.value
                                    if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                        if (isNumberBlocked) {
                                            showUnblockNumberDialog = true
                                        } else {
                                            showBlockNumberDialog = true
                                        }
                                    } else {
                                        val threadId = viewModel.getThreadId()
                                        if (threadId != null) {
                                            val phoneFromThread = viewModel.getPhoneNumberFromThreadId(threadId)
                                            if (!phoneFromThread.isNullOrEmpty()) {
                                                viewModel.setPhoneNumberForThread(threadId, phoneFromThread)
                                                if (isNumberBlocked) {
                                                    showUnblockNumberDialog = true
                                                } else {
                                                    showBlockNumberDialog = true
                                                }
                                            } else {
                                                Toast.makeText(context, "Không thể lấy số điện thoại", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            Toast.makeText(context, "Không thể lấy số điện thoại", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onUnblockNumber = {
                                    showDropdownMenu = false
                                    val phoneNumber = viewModel.phoneNumber.value
                                    
                                    if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                        showUnblockNumberDialog = true
                                    } else {
                                        Toast.makeText(context, "Không thể lấy số điện thoại", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                isNumberBlocked = isNumberBlocked,
                                onAddContact = {
                                    try {
                                        navController.navigate(Destination.AddContact.withArgs(phoneNumber?:"","false"))
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Navigation failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onViewProfile = {
                                    navController.navigate(
                                        Destination.ViewProfile.withArgs(
                                            phoneNumber ?: "","",
                                            "false"
                                        )
                                    )
                                },
                                onDeleteConvention = {
                                    showDropdownMenu = false
                                    showDeleteConversationDialog = true
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
            },
            )
        }
    }, floatingActionButton = {
        if (showFab && messages.isNotEmpty()) { // Chỉ hiển thị FAB khi cuộn lên và không thấy tin nhắn cuối
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        // Tính toán vị trí cuối cùng khi nhóm tin nhắn theo ngày
                        val groupedMessages = messages.groupBy { message ->
                            val calendar = java.util.Calendar.getInstance().apply {
                                timeInMillis = message.timestamp
                            }
                            "${calendar.get(java.util.Calendar.YEAR)}-${calendar.get(java.util.Calendar.DAY_OF_YEAR)}"
                        }
                        
                        // Tính tổng số item: messages + date separators
                        val totalItems = messages.size + groupedMessages.size
                        if (totalItems > 0) {
                            listState.animateScrollToItem(totalItems - 1)
                        }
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
    }, content = { paddingValues ->
        val threadIdLong = threadId.toLongOrNull() ?: 0L
        LaunchedEffect(threadIdLong) {
            if (threadIdLong != 0L) {
                viewModel.loadSimInfo()
                viewModel.loadMessages(threadIdLong)
                viewModel.markMessagesAsRead(threadIdLong)
                val phoneNumber = viewModel.phoneNumber.value
                if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                    isNumberBlocked = BlockedNumbersManager.isNumberBlocked(context, phoneNumber)
                    shortCodeMessage = ShortCodeUtils.getShortCodeMessage(phoneNumber ?: "")
                }
            } else {
                navController.navigateUp()
            }
        }

        val hasSmsPermission by viewModel.hasSmsPermission.collectAsState()
        val hasSendSmsPermission by viewModel.hasSendSmsPermission.collectAsState()
        val hasPhoneStatePermission by viewModel.hasPhoneStatePermission.collectAsState()
        val simInfoList by viewModel.simInfoList.collectAsState()
        val selectedSim by viewModel.selectedSim.collectAsState()
        var showReadPermissionDialog by remember { mutableStateOf(!hasSmsPermission) }
        var showSendPermissionDialog by remember { mutableStateOf(false) }
        var showPhoneStatePermissionDialog by remember { mutableStateOf(!hasPhoneStatePermission) }
        var messageText by remember { mutableStateOf("") }
        var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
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

        val locationLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                val locationUrl = result.data?.getStringExtra("location_url")
                if (!locationUrl.isNullOrEmpty()) {
                    messageText = locationUrl
                }
            }
        }

        val smsRoleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val isDefault = result.resultCode == android.app.Activity.RESULT_OK
            android.util.Log.d("MessageScreen", "Trạng thái SMS mặc định: $isDefault")
            if (isDefault) {
                isDefaultSms = true
            }
        }

        LaunchedEffect(hasSmsPermission) {
            if (hasSmsPermission) {
                viewModel.loadMessages(threadIdLong)
            }
        }

        LaunchedEffect(hasPhoneStatePermission) {
            if (hasPhoneStatePermission) {
                viewModel.loadSimInfo()
                // Reload messages sau khi có SIM info để mapping đúng
                if (threadIdLong != 0L) {
                    viewModel.loadMessages(threadIdLong)
                }
            }
        }

        

        LaunchedEffect(Unit) {
            EventBus.getDefault().register(object : Any() {
                @Subscribe
                fun onRefreshConversations(event: Events.RefreshConversations) {
                    if (threadIdLong != 0L) {
                        viewModel.loadMessages(threadIdLong)
                    }
                }
                
                @Subscribe
                fun onRefreshMessages(event: Events.RefreshMessages) {
                    if (threadIdLong != 0L && isScreenVisible) {
                        // Nếu màn hình đang hiển thị, refresh tin nhắn và đánh dấu đã đọc
                        viewModel.loadMessages(threadIdLong)
                        viewModel.markMessagesAsRead(threadIdLong)
                        
                        // Scroll xuống cuối sau khi refresh
                        scope.launch {
                            kotlinx.coroutines.delay(200) // Delay để đảm bảo tin nhắn đã được load
                            if (messages.isNotEmpty()) {
                                // Tính toán vị trí cuối cùng khi nhóm tin nhắn theo ngày
                                val groupedMessages = messages.groupBy { message ->
                                    val calendar = java.util.Calendar.getInstance().apply {
                                        timeInMillis = message.timestamp
                                    }
                                    "${calendar.get(java.util.Calendar.YEAR)}-${calendar.get(java.util.Calendar.DAY_OF_YEAR)}"
                                }
                                
                                // Tính tổng số item: messages + date separators
                                val totalItems = messages.size + groupedMessages.size
                                if (totalItems > 0) {
                                    listState.animateScrollToItem(totalItems - 1)
                                }
                            }
                        }
                    }
                }
            })
        }
        LaunchedEffect(Unit) {
            viewModel.phoneNumber.collect { phoneNumber ->
                if (phoneNumber != null && phoneNumber != "Đang tải...") {
                    // Cập nhật trạng thái chặn khi phoneNumber thay đổi
                    isNumberBlocked = BlockedNumbersManager.isNumberBlocked(context, phoneNumber)
                    shortCodeMessage = ShortCodeUtils.getShortCodeMessage(phoneNumber)
                    android.util.Log.d("MessageScreen", "PhoneNumber changed: $phoneNumber, isBlocked: $isNumberBlocked, shortCodeMessage: $shortCodeMessage")
                }
            }
        }

        LaunchedEffect(Unit) {
            // Screen is visible when this LaunchedEffect runs
            isScreenVisible = true
            
            // When this LaunchedEffect is cancelled (screen is disposed), set visible to false
            try {
                kotlinx.coroutines.delay(Long.MAX_VALUE)
            } catch (e: kotlinx.coroutines.CancellationException) {
                isScreenVisible = false
                throw e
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
                })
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
                })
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
                })
        }

        // Set loading = false sau khi load tin nhắn xong
        LaunchedEffect(threadIdLong, hasSmsPermission) {
            if (threadIdLong != 0L && hasSmsPermission) {
                // Delay để đảm bảo loadMessages đã hoàn tất
                kotlinx.coroutines.delay(500) 
                isLoadingMessages = false
            }
        }
        
        // Xử lý scroll khi tin nhắn thay đổi (bao gồm cả khi vào màn hình lần đầu)
        LaunchedEffect(messages) {
            // Scroll xuống cuối nếu có tin nhắn và không đang loading
            if (messages.isNotEmpty() && !isLoadingMessages) {
                // Delay một chút để đảm bảo UI đã được cập nhật
                kotlinx.coroutines.delay(100)
                
                // Tính toán vị trí cuối cùng khi nhóm tin nhắn theo ngày
                val groupedMessages = messages.groupBy { message ->
                    val calendar = java.util.Calendar.getInstance().apply {
                        timeInMillis = message.timestamp
                    }
                    "${calendar.get(java.util.Calendar.YEAR)}-${calendar.get(java.util.Calendar.DAY_OF_YEAR)}"
                }
                
                // Tính tổng số item: messages + date separators
                val totalItems = messages.size + groupedMessages.size
                if (totalItems > 0) {
                    listState.animateScrollToItem(totalItems - 1)
                }
            }
        }
        
        // Đảm bảo scroll xuống cuối khi vào màn hình lần đầu (sau khi loading xong)
        LaunchedEffect(isLoadingMessages) {
            if (!isLoadingMessages && messages.isNotEmpty()) {
                // Delay để đảm bảo UI đã render xong
                kotlinx.coroutines.delay(200)
                
                // Tính toán vị trí cuối cùng khi nhóm tin nhắn theo ngày
                val groupedMessages = messages.groupBy { message ->
                    val calendar = java.util.Calendar.getInstance().apply {
                        timeInMillis = message.timestamp
                    }
                    "${calendar.get(java.util.Calendar.YEAR)}-${calendar.get(java.util.Calendar.DAY_OF_YEAR)}"
                }
                
                // Tính tổng số item: messages + date separators
                val totalItems = messages.size + groupedMessages.size
                if (totalItems > 0) {
                    listState.animateScrollToItem(totalItems - 1)
                }
            }
        }

        // Delete confirmation dialog
        if (showDeleteConfirmationDialog) {
            LDialog(
                titleText = "Xác nhận xóa",
                descriptionText = "Bạn có chắc chắn muốn xóa ${selectedMessages.size} tin nhắn đã chọn? Hành động này không thể hoàn tác.",
                confirmText = "Xác nhận",
                dismissText = "Hủy",
                onDismiss = {
                    showDeleteConfirmationDialog = false
                },
                onConfirm = {
                    viewModel.deleteSelectedMessages()
                    showDeleteConfirmationDialog = false
                })
        }

        // Xóa var showSheet và ModalBottomSheet vì không sử dụng
        
        // Hiển thị cảnh báo SMS mặc định nếu chưa được đặt
        if (!isDefaultSms) {
            MessageDefaultSmsWarning(
                context = context,
                smsRoleLauncher = smsRoleLauncher
            )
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

                    val error by viewModel.error.collectAsState()

                    if (error != null) {
                        Text(
                            text = error!!, modifier = Modifier.padding(16.dp), color = Color.Red
                        )
                    } else if (isLoadingMessages) {
                        // Hiển thị trắng khi đang loading
                        // Không hiển thị gì cả
                    } else if (messages.isEmpty()) {
                        // Empty state khi không có tin nhắn nào (chỉ hiển thị sau khi load xong)
                        val contactDisplayName by viewModel.contactDisplayName.collectAsState()
                        EmptyMessageState(contactDisplayName = contactDisplayName)
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            // Group messages by date
                            val groupedMessages = messages.groupBy { message ->
                                val calendar = java.util.Calendar.getInstance().apply {
                                    timeInMillis = message.timestamp
                                }
                                "${calendar.get(java.util.Calendar.YEAR)}-${calendar.get(java.util.Calendar.DAY_OF_YEAR)}"
                            }

                            groupedMessages.forEach { (dateKey, messagesInDay) ->
                                // Add date separator
                                item(key = "date_$dateKey") {
                                    DateSeparator(formatDateSeparator(messagesInDay.first().timestamp, context))
                                }

                                // Add messages for this day
                                items(messagesInDay, key = { it.id }) { message ->
                                    MessageItem(
                                        message = message,
                                        selectionMode = selectionMode,
                                        isSelected = message.id in selectedMessages,
                                        onClick = {
                                            if (selectionMode) {
                                                viewModel.toggleMessageSelection(message.id)
                                            }
                                        },
                                        onLongClick = {
                                            // This will be called after animation completes
                                            if (!selectionMode) {
                                                viewModel.toggleSelectionMode()
                                                viewModel.toggleMessageSelection(message.id)
                                            }
                                        },
                                        onRetryMessage = { retryText ->
                                            // Cập nhật input field với nội dung tin nhắn thất bại
                                            messageText = retryText
                                        },
                                        onSetMessageToResend = { messageId ->
                                            viewModel.setMessageToResend(messageId)
                                        },
                                        onLinkClick = { url ->
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Không thể mở link: $url", Toast.LENGTH_SHORT).show()
                                            }
                                        })
                                }
                            }
                        }
                    }
                }

                // PHẦN 2: Input field (luôn luôn hiển thị)
                // Hiển thị UI khác nhau tùy vào chế độ selection
                if (selectionMode) {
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
                        if (selectedMessages.size == 1) {
                            // Khi chọn 1 tin nhắn: Sao chép, Xoá, Chia sẻ, Chuyển tiếp, Thêm (mỗi item chiếm 1/5 chiều rộng)
                            SelectionActionItem(
                                icon = R.drawable.ic_copy_message,
                                label = "Sao chép",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    // Copy to clipboard
                                    val selectedMessage =
                                        messages.find { it.id in selectedMessages }
                                    selectedMessage?.let { message ->
                                        val clipboard =
                                            context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        val clip = android.content.ClipData.newPlainText(
                                            "message", message.text
                                        )
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(
                                            context, "Đã sao vào bộ nhớ tạm", Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    viewModel.deselectAllMessages()
                                    viewModel.toggleSelectionMode()
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_remove_2,
                                label = "Xoá",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    showDeleteConfirmationDialog = true
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_share_3,
                                label = "Chia sẻ",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val selectedMessage =
                                        messages.find { it.id in selectedMessages }
                                    selectedMessage?.let { message ->
                                        val shareIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, message.text)
                                            type = "text/plain"
                                        }
                                        context.startActivity(
                                            Intent.createChooser(
                                                shareIntent, "Chia sẻ tin nhắn"
                                            )
                                        )
                                    }
                                    viewModel.deselectAllMessages()
                                    viewModel.toggleSelectionMode()
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_forward_mesage,
                                label = "Chuyển tiếp",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        "Chức năng chuyển tiếp đang xây dựng",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    viewModel.deselectAllMessages()
                                    viewModel.toggleSelectionMode()
                                })
                        } else {
                            // Khi chọn nhiều tin nhắn: chỉ Xoá và Chuyển tiếp (mỗi item chiếm 1/2 chiều rộng)
                            SelectionActionItem(
                                icon = R.drawable.ic_remove_2,
                                label = "Xoá",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    showDeleteConfirmationDialog = true
                                })

                            SelectionActionItem(
                                icon = R.drawable.ic_forward_mesage,
                                label = "Chuyển tiếp",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        "Chức năng chuyển tiếp đang xây dựng",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    viewModel.deselectAllMessages()
                                    viewModel.toggleSelectionMode()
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
                    val phoneNumber = viewModel.phoneNumber.value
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
                                            navController.navigate(
                                                Destination.ReportPhone.withArgs(
                                                    phoneNumber
                                                )
                                            )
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
                                            navController.navigate(
                                                Destination.ViewProfile.withArgs(
                                                    phoneNumber ?: "","",
                                                    "false"
                                                )
                                            )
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
                            maxLines = 3, // Giới hạn tối đa 3 dòng
                            minLines = 1, // Tối thiểu 1 dòng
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
                                .padding(horizontal = 12.dp), // Bỏ .height(51.dp) để tự động điều chỉnh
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
                                        painter = painterResource(id = R.drawable.ic_sms_permission),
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
                                            Toast.makeText(
                                                context, "Chức năng đang xây dựng", Toast.LENGTH_SHORT
                                            ).show()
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

                                                Toast.makeText(
                                                    context,
                                                    "SIM$simNumber - $simName",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }, contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_sim_app),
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
//                                Icon(
//                                    painter = painterResource(id = R.drawable.ic_tag),
//                                    contentDescription = "Đính kèm",
//                                    tint = Color(0xFF9E9E9E),
//                                    modifier = Modifier
//                                        .size(20.dp)
//                                        .clickable {
//                                            showAttachmentPicker = true
//                                        }
//                                )
                                Icon(
                                    painter = painterResource(id = ChatR.drawable.ic_location),
                                    contentDescription = "Vị trí",
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable {
                                            // Launch LocationActivity for result
                                            val intent = Intent(context, LocationActivity::class.java)
                                            locationLauncher.launch(intent)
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
                                            } else if (hasSendSmsPermission) {
                                                // Log thông tin SIM trước khi gửi
                                                val currentSim = selectedSim
                                                android.util.Log.d("MessageScreen", "Sending message with SIM: ${currentSim?.displayName} (ID: ${currentSim?.subscriptionId})")
                                                viewModel.sendMessage(threadIdLong, messageText)
                                                messageText = ""
                                                // Clear messageToResend sau khi gửi
                                                viewModel.clearMessageToResend()
                                            } else {
                                                showSendPermissionDialog = true
                                            }
                                        }
                                    }, 
                                    enabled = messageText.isNotBlank() && 
                                        (shortCodeMessage == null || viewModel.phoneNumber.value?.let { ShortCodeUtils.canReplyToShortCode(it) } ?: true)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .background(
                                                color = when {
                                                    !messageText.isNotBlank() -> Color.Gray
                                                    shortCodeMessage != null && viewModel.phoneNumber.value?.let { !ShortCodeUtils.canReplyToShortCode(it) } == true -> Color(0xFFE53E3E) // Màu đỏ cho short code không thể trả lời
                                                    else -> Color(0xFF24A85D) // Màu xanh bình thường
                                                }, 
                                                shape = CircleShape
                                            ), 
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_send_mess),
                                            contentDescription = "Micro",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                        }
                        if (showEmojiPicker) {
                            EmojiPicker(
                                onEmojiSelected = { emoji ->
                                    messageText += emoji
                                },
                                onDismiss = {
                                    showEmojiPicker = false
                                }
                            )
                        }
                        
                        if (showAttachmentPicker) {
                            AttachmentPicker(
                                onDismiss = { showAttachmentPicker = false },
                                onImageSelected = { uri ->
                                    // Handle image selection - add to message text
                                    messageText += "\n[Đã chọn hình ảnh: ${uri.lastPathSegment}]"
                                    Toast.makeText(context, "Đã chọn hình ảnh", Toast.LENGTH_SHORT).show()
                                },
                                onVideoSelected = { uri ->
                                    // Handle video selection - add to message text
                                    messageText += "\n[Đã chọn video: ${uri.lastPathSegment}]"
                                    Toast.makeText(context, "Đã chọn video", Toast.LENGTH_SHORT).show()
                                },
                                onAudioSelected = { uri ->
                                    // Handle audio selection - add to message text
                                    messageText += "\n[Đã chọn file âm thanh: ${uri.lastPathSegment}]"
                                    Toast.makeText(context, "Đã chọn file âm thanh", Toast.LENGTH_SHORT).show()
                                },
                                onFileSelected = { uri ->
                                    // Handle file selection - add to message text
                                    messageText += "\n[Đã chọn file: ${uri.lastPathSegment}]"
                                    Toast.makeText(context, "Đã chọn file", Toast.LENGTH_SHORT).show()
                                },
                                onCameraClick = {
                                    // Launch camera intent
                                    val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                                    try {
                                        context.startActivity(cameraIntent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Không thể mở camera", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onVideoRecordClick = {
                                    // Launch video recording intent
                                    val videoIntent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
                                    try {
                                        context.startActivity(videoIntent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Không thể mở camera quay video", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onAudioRecordClick = {
                                    // Show audio recording options dialog
                                    showAudioRecordingOptions = true
                                },
                                onContactSelected = {
                                    // Launch contact picker
                                    val contactIntent = Intent(Intent.ACTION_PICK, android.provider.ContactsContract.Contacts.CONTENT_URI)
                                    try {
                                        context.startActivity(contactIntent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Không thể mở danh bạ", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Dialog xác nhận chặn/bỏ chặn số
        if (showBlockNumberDialog) {
            val phoneNumber = viewModel.phoneNumber.value ?: ""
            BlockNumberDialog(
                isBlocking = true,
                phoneNumber = phoneNumber,
                onDismiss = { showBlockNumberDialog = false },
                onConfirm = {
                    // Chặn số trong SharedPreferences database
                    scope.launch {
                        val success = BlockedNumbersManager.addBlockedNumber(context, phoneNumber, "Chặn từ MessageScreen")
                        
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
                        navController.navigateUp()
                    }
                    showBlockNumberDialog = false
                }
            )
        }
        
        if (showUnblockNumberDialog) {
            val phoneNumber = viewModel.phoneNumber.value ?: ""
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
                            navController.navigateUp()
                        } else {
                            Toast.makeText(context, "Lỗi khi bỏ chặn số $phoneNumber", Toast.LENGTH_SHORT).show()
                        }
                    }
                    showUnblockNumberDialog = false
                }
            )
        }
        
        // Dialog xác nhận xóa hội thoại
        if (showDeleteConversationDialog) {
            LDialog(
                titleText = "Xác nhận xóa",
                descriptionText = "Bạn có chắc chắn muốn xóa toàn bộ hội thoại này? Hành động này không thể hoàn tác.",
                confirmText = "Xác nhận",
                dismissText = "Hủy",
                onDismiss = {
                    showDeleteConversationDialog = false
                    Log.d("MessageScreen", "Hủy xóa hội thoại")
                },
                onConfirm = {
                    scope.launch {
                        try {
                            val threadIdLong = threadId.toLongOrNull()
                            if (threadIdLong != null) {
                                Log.d("MessageScreen", "Đang xóa hội thoại với threadId: $threadIdLong")
                                
                                // Xóa tin nhắn SMS
                                val smsDeleted = context.contentResolver.delete(
                                    Telephony.Sms.CONTENT_URI,
                                    "${Telephony.Sms.THREAD_ID} = ?",
                                    arrayOf(threadIdLong.toString())
                                )
                                
                                // Xóa tin nhắn MMS
                                val mmsDeleted = context.contentResolver.delete(
                                    Telephony.Mms.CONTENT_URI,
                                    "${Telephony.Mms.THREAD_ID} = ?",
                                    arrayOf(threadIdLong.toString())
                                )
                                
                                android.util.Log.d("MessageScreen", "SMS deleted: $smsDeleted, MMS deleted: $mmsDeleted")
                                
                                // Gửi event để refresh conversation list
                                EventBus.getDefault().post(Events.RefreshConversations())
                                
                                // Hiển thị thông báo thành công
                                Toast.makeText(context, "Đã xóa hội thoại thành công", Toast.LENGTH_SHORT).show()
                                
                                // Quay lại conversation list
                                navController.navigateUp()
                            } else {
                                Toast.makeText(context, "Không thể xóa hội thoại: ThreadId không hợp lệ", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("MessageScreen", "Lỗi khi xóa hội thoại: ${e.message}")
                            Toast.makeText(context, "Lỗi khi xóa hội thoại: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                    showDeleteConversationDialog = false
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
    })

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