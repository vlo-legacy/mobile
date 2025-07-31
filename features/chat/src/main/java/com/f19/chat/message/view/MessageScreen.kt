package com.f19.chat.message.view

import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import java.util.regex.Pattern
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.message.viewmodel.Message
import com.f19.chat.message.viewmodel.MessageViewModel
import com.f19.chat.message.view.widget.MessageMultiSelectTopBar
import com.f19.chat.conversation.view.widget.isDefaultSmsApp
import com.f19.designsystem.components.dilog.LDialog
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsHandball
import androidx.compose.material3.TabRow
import androidx.compose.material3.Tab
import androidx.compose.ui.graphics.vector.ImageVector
import com.f19.common.utils.formatDateSeparator
import com.f19.common.utils.formatTimestamp
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.common.utils.ShortCodeUtils
import com.f19.common.Events
import com.f19.common.BlockedNumbersManager
import kotlinx.coroutines.CoroutineScope
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe


// Emoji categories and data
data class EmojiCategory(
    val icon: Any, // Resource ID for category icon or ImageVector
    val emojis: List<String>
)

// Emoji picker implementation
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmojiPicker(
    onEmojiSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    scope: CoroutineScope = rememberCoroutineScope() // Add scope as a parameter with default value
) {
    // Modify the emoji categories to use existing or system icons
    val categories = listOf(
        EmojiCategory(R.drawable.ic_face, generateSmileEmojis()),
        EmojiCategory(R.drawable.ic_face, generateHeartEmojis()),
        EmojiCategory(R.drawable.ic_face, generateAnimalEmojis()),
        EmojiCategory(R.drawable.ic_face, generateFoodEmojis()),
        EmojiCategory(R.drawable.ic_face, generateActivityEmojis()),
        EmojiCategory(R.drawable.ic_face, generateTravelEmojis())
    )

    // Alternative implementation using Material Icons
    val categoriesWithMaterialIcons = listOf(
        EmojiCategory(Icons.Default.Mood, generateSmileEmojis()),
        EmojiCategory(Icons.Default.Favorite, generateHeartEmojis()),
        EmojiCategory(Icons.Default.Pets, generateAnimalEmojis()),
        EmojiCategory(Icons.Default.Restaurant, generateFoodEmojis()),
        EmojiCategory(Icons.Default.SportsHandball, generateActivityEmojis()),
        EmojiCategory(Icons.Default.DirectionsCar, generateTravelEmojis())
    )

    val pagerState = rememberPagerState(pageCount = { categories.size })

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        // Category tabs
        TabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = Color.White,
            contentColor = Color(0xFF24A85D)
        ) {
            categories.forEachIndexed { index, category ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = {
                        // Use coroutine to scroll pager
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    icon = {
                        when (val icon = category.icon) {
                            is Int -> Icon(
                                painter = painterResource(id = icon),
                                contentDescription = "Emoji category",
                                modifier = Modifier.size(24.dp)
                            )
                            is ImageVector -> Icon(
                                imageVector = icon,
                                contentDescription = "Emoji category",
                                modifier = Modifier.size(24.dp)
                            )
                            else -> Box {} // Fallback empty box
                        }
                    }
                )
            }
        }

        // Emoji grid pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { pageIndex ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(8),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories[pageIndex].emojis) { emoji ->
                    Text(
                        text = emoji,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier
                            .clickable { 
                                onEmojiSelected(emoji)
                                onDismiss()
                            }
                            .padding(8.dp)
                    )
                }
            }
        }

        // Backspace and close buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                // Backspace functionality removed as it requires access to messageText
            }) {
                Icon(
                    imageVector = Icons.Default.Backspace,
                    contentDescription = "Xóa",
                    tint = Color(0xFF666666)
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Đóng",
                    tint = Color(0xFF666666)
                )
            }
        }
    }
}

// Function để tạo AnnotatedString với link có thể click
fun createClickableText(text: String, onLinkClick: (String) -> Unit): AnnotatedString {
    val urlPattern = Pattern.compile(
        "(https?://[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "(www\\.[\\w\\-._~:/?#\\[\\]@!\\$&'\\(\\)\\*\\+,;=.%]+)|" +
        "([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})"
    )
    
    val matcher = urlPattern.matcher(text)
    val annotatedString = buildAnnotatedString {
        var lastEnd = 0
        
        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()
            val url = matcher.group()
            
            // Thêm text trước link
            append(text.substring(lastEnd, start))
            
            // Thêm link với annotation
            pushStringAnnotation("url", url ?: "")
            withStyle(SpanStyle(
                color = Color(0xFF2196F3), // Màu xanh cho link
                textDecoration = TextDecoration.Underline
            )) {
                append(url ?: "")
            }
            pop()
            
            lastEnd = end
        }
        
        // Thêm phần text còn lại
        if (lastEnd < text.length) {
            append(text.substring(lastEnd))
        }
    }
    
    return annotatedString
}

// Emoji generation functions
fun generateSmileEmojis(): List<String> = listOf(
    "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", 
    "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩", 
    "😘", "😗", "😚", "😙", "😋", "😛", "😜", "🤪", 
    "😝", "🤑", "🤗", "🤭", "🤫", "🤔", "🤐", "🤨"
)

fun generateHeartEmojis(): List<String> = listOf(
    "❤️", "🧡", "💛", "💚", "💙", "💜", "🤎", "🖤", 
    "🤍", "💕", "💞", "💓", "💗", "💖", "💘", "💝"
)

fun generateAnimalEmojis(): List<String> = listOf(
    "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", 
    "🐨", "🐯", "🦁", "🐮", "🐷", "🐽", "🐸", "🐒"
)

fun generateFoodEmojis(): List<String> = listOf(
    "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", 
    "🍒", "🍍", "🥝", "🍅", "🥑", "🥦", "🥒", "🌽"
)

fun generateActivityEmojis(): List<String> = listOf(
    "👍", "👎", "👏", "🙌", "🤝", "🤲", "👋", "🤙", 
    "💪", "🦵", "🦶", "👂", "👃", "🧠", "🦷", "🦴"
)

fun generateTravelEmojis(): List<String> = listOf(
    "🚗", "🚕", "🚙", "🚌", "🚎", "🏎️", "🚓", "🚑", 
    "🚒", "🚐", "🛻", "🚚", "🚛", "🚜", "🛵", "🏍️"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MessageScreen(
    navController: NavController, threadId: String, viewModel: MessageViewModel = hiltViewModel()
) {
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var showFab by remember { mutableStateOf(false) }
    var showDropdownMenu by remember { mutableStateOf(false) }
            var showEmojiPicker by remember { mutableStateOf(false) }
        var showBlockNumberDialog by remember { mutableStateOf(false) }
        var showUnblockNumberDialog by remember { mutableStateOf(false) }
        var isNumberBlocked by remember { mutableStateOf(false) }
        var shortCodeMessage by remember { mutableStateOf<String?>(null) }
    
    val context = LocalContext.current
    
    // State để track trạng thái SMS mặc định
    var isDefaultSms by remember { mutableStateOf(isDefaultSmsApp(context)) }

    // Thu thập trạng thái messages từ ViewModel
    val messages by viewModel.messages.collectAsState()
    val selectionMode by viewModel.selectionMode.collectAsState()
    val selectedMessages by viewModel.selectedMessages.collectAsState()
    // Theo dõi trạng thái cuộn để hiển thị FAB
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
                title = {
                val contactDisplayName by viewModel.contactDisplayName.collectAsState()
                Text(
                    text = contactDisplayName
                        ?: "Đang tải...", // Hiển thị tên contact hoặc số điện thoại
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
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Quay lại"
                    )
                }
            }, actions = {
                val phoneNumber by viewModel.phoneNumber.collectAsState()
                
                // Kiểm tra nếu là short code không thể trả lời
                val isNonReplyableShortCode = phoneNumber?.let { number ->
                    number != "Đang tải..." && 
                    shortCodeMessage != null && 
                    !ShortCodeUtils.canReplyToShortCode(number)
                } ?: false
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chỉ hiển thị nút gọi điện nếu không phải short code không thể trả lời
                    if (!isNonReplyableShortCode) {
                        IconButton(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(24.dp),
                            onClick = {
                                if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                    val callIntent = Intent(Intent.ACTION_CALL).apply {
                                        data = android.net.Uri.parse("tel:$phoneNumber")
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
                        IconButton(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(24.dp),
                            onClick = {
                                if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                    val callIntent = Intent(Intent.ACTION_CALL).apply {
                                        data = android.net.Uri.parse("tel:$phoneNumber")
                                    }
                                    try {
                                        context.startActivity(callIntent)
                                        android.util.Log.d("MessageTopBar", "Initiating voice call to: $phoneNumber")
                                    } catch (e: Exception) {
                                        android.util.Log.e("MessageTopBar", "Error initiating voice call: ${e.message}")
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
                            MessageDropdownMenuItems(
                                onItemClick = {
                                    showDropdownMenu = false
                                    android.util.Log.d("MessageTopBar", "Menu item clicked")
                                },
                                onBlockNumber = {
                                    android.util.Log.d("MessageScreen", "=== BLOCK NUMBER CLICKED ===")
                                    showDropdownMenu = false
                                    // Lấy số điện thoại từ ViewModel
                                    val phoneNumber = viewModel.phoneNumber.value
                                    android.util.Log.d("MessageScreen", "Block number clicked, phoneNumber: '$phoneNumber'")
                                    
                                    if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                        // Hiển thị dialog xác nhận chặn số
                                        android.util.Log.d("MessageScreen", "Setting showBlockNumberDialog = true")
                                        showBlockNumberDialog = true
                                        android.util.Log.d("MessageScreen", "Showing block dialog for: $phoneNumber")
                                    } else {
                                        android.util.Log.d("MessageScreen", "Phone number is null/empty, trying fallback...")
                                        // Thử lấy số điện thoại từ threadId
                                        val threadId = viewModel.getThreadId()
                                        android.util.Log.d("MessageScreen", "ThreadId: $threadId")
                                        
                                        if (threadId != null) {
                                            val phoneFromThread = viewModel.getPhoneNumberFromThreadId(threadId)
                                            android.util.Log.d("MessageScreen", "Trying to get phone from threadId: $threadId, result: $phoneFromThread")
                                            
                                            if (!phoneFromThread.isNullOrEmpty()) {
                                                // Cập nhật phoneNumber và hiển thị dialog
                                                viewModel.setPhoneNumberForThread(threadId, phoneFromThread)
                                                android.util.Log.d("MessageScreen", "Setting showBlockNumberDialog = true (fallback)")
                                                showBlockNumberDialog = true
                                                android.util.Log.d("MessageScreen", "Showing block dialog for: $phoneFromThread")
                                            } else {
                                                android.util.Log.d("MessageScreen", "Phone from thread is null/empty")
                                                Toast.makeText(context, "Không thể lấy số điện thoại", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            android.util.Log.d("MessageScreen", "ThreadId is null")
                                            Toast.makeText(context, "Không thể lấy số điện thoại", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onUnblockNumber = {
                                    android.util.Log.d("MessageScreen", "=== UNBLOCK NUMBER CLICKED ===")
                                    showDropdownMenu = false
                                    // Lấy số điện thoại từ ViewModel
                                    val phoneNumber = viewModel.phoneNumber.value
                                    android.util.Log.d("MessageScreen", "Unblock number clicked, phoneNumber: '$phoneNumber'")
                                    
                                    if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                                        // Hiển thị dialog xác nhận bỏ chặn số
                                        android.util.Log.d("MessageScreen", "Setting showUnblockNumberDialog = true")
                                        showUnblockNumberDialog = true
                                        android.util.Log.d("MessageScreen", "Showing unblock dialog for: $phoneNumber")
                                    } else {
                                        Toast.makeText(context, "Không thể lấy số điện thoại", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                isNumberBlocked = isNumberBlocked
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }, colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White, titleContentColor = Color.White
            )
            )
        }
    }, floatingActionButton = {
        if (showFab && messages.isNotEmpty()) { // Chỉ hiển thị FAB khi cuộn lên và không thấy tin nhắn cuối
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        listState.animateScrollToItem(messages.size - 1) // Cuộn đến tin nhắn cuối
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
    }, content = { padding ->
        val threadIdLong = threadId.toLongOrNull() ?: 0L
        LaunchedEffect(threadIdLong) {
            if (threadIdLong != 0L) {
                // Load SIM info trước để có đầy đủ thông tin mapping
                viewModel.loadSimInfo()
                viewModel.loadMessages(threadIdLong)
                viewModel.markMessagesAsRead(threadIdLong)
                
                // Kiểm tra trạng thái chặn của số điện thoại
                val phoneNumber = viewModel.phoneNumber.value
                if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
                    isNumberBlocked = BlockedNumbersManager.isNumberBlocked(context, phoneNumber)
                    
                    // Kiểm tra short code
                    shortCodeMessage = ShortCodeUtils.getShortCodeMessage(phoneNumber)
                }
            } else {
                navController.popBackStack()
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

    val smsRoleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val isDefault = result.resultCode == android.app.Activity.RESULT_OK
        android.util.Log.d("MessageScreen", "Trạng thái SMS mặc định: $isDefault")
        if (isDefault) {
            // Cập nhật state local ngay lập tức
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

    // Lắng nghe event cập nhật tin nhắn mới
    LaunchedEffect(Unit) {
        EventBus.getDefault().register(object : Any() {
            @Subscribe
            fun onRefreshConversations(event: Events.RefreshConversations) {
                android.util.Log.d("MessageScreen", "Received RefreshConversations event, reloading messages")
                if (threadIdLong != 0L) {
                    viewModel.loadMessages(threadIdLong)
                }
            }
        })
    }
    
    // Theo dõi thay đổi phoneNumber để cập nhật short code message
    LaunchedEffect(viewModel.phoneNumber.value) {
        val phoneNumber = viewModel.phoneNumber.value
        if (!phoneNumber.isNullOrEmpty() && phoneNumber != "Đang tải...") {
            shortCodeMessage = ShortCodeUtils.getShortCodeMessage(phoneNumber)
        }
    }

    // Polling để kiểm tra tin nhắn mới định kỳ (backup mechanism)
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(5000) // Kiểm tra mỗi 5 giây
            if (threadIdLong != 0L && hasSmsPermission) {
                viewModel.loadMessages(threadIdLong)
            }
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

        val sheetState = rememberModalBottomSheetState()

            LaunchedEffect(messages, messageText) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Tự động cuộn xuống tin nhắn mới nhất khi có tin nhắn mới
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            // Chỉ cuộn tự động nếu đang ở cuối danh sách
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            val isAtBottom = lastVisibleItem?.index == messages.size - 1
            if (isAtBottom) {
                listState.animateScrollToItem(messages.size - 1)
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

        LoadingOverlay(
            isLoading = viewModel.isLoading.collectAsState().value, title = "Đang tải..."
        ) {
            var showSheet by remember { mutableStateOf(false) }
            
            // Hiển thị cảnh báo SMS mặc định nếu chưa được đặt
            if (!isDefaultSms) {
                MessageDefaultSmsWarning(
                    context = context,
                    smsRoleLauncher = smsRoleLauncher
                )
            }

            if (showSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false },
                    sheetState = sheetState,
                    containerColor = Color.White,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Chọn SIM",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        simInfoList.forEach { sim ->
                            Row(modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectSim(sim)
                                    showSheet = false
                                }
                                .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = sim.displayName,
                                    style = TextStyle(fontSize = 16.sp),
                                    modifier = Modifier.weight(1f)
                                )
                                if (sim == selectedSim) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.check),
                                        contentDescription = "Đã chọn",
                                        tint = Color(0xFF24A85D),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                        })
                    }) {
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
                } else if (messages.isEmpty()) {
                    // Empty state khi không có tin nhắn nào
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_empty_message),
                                contentDescription = "No messages",
                                modifier = Modifier.height(187.dp).width(234.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Chưa có tin nhắn SMS nào",
                                style = TextStyle(
                                    fontSize = 18.75.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFF4A4A4A),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            val contactDisplayName by viewModel.contactDisplayName.collectAsState()
                            Text(
                                text = "Bắt đầu viết tin nhắn với ${contactDisplayName ?: "Null"}",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF9E9E9E),
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                DateSeparator(formatDateSeparator(messagesInDay.first().timestamp))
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
                                        // Set message to resend trong ViewModel
                                        viewModel.setMessageToResend(messageId)
                                    },
                                    onLinkClick = { url ->
                                        // Mở link trong trình duyệt
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Không thể mở link: $url", Toast.LENGTH_SHORT).show()
                                        }
                                    })
                            }
                            

                        }
                    }
                }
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
                                icon = R.drawable.ic_share,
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

                            SelectionActionItem(
                                icon = R.drawable.ic_pagination,
                                label = "Thêm",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        "Chức năng thêm đang xây dựng",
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

                    // Kiểm tra nếu là short code không thể trả lời
                    val phoneNumber = viewModel.phoneNumber.value
                    val isNonReplyableShortCode = phoneNumber?.let { number ->
                        number != "Đang tải..." && 
                        shortCodeMessage != null && 
                        !ShortCodeUtils.canReplyToShortCode(number)
                    } ?: false

                    if (isNonReplyableShortCode) {
                        // UI cho short code không thể trả lời
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            // Row chứa các nút hành động
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Nút "Báo cáo"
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
                        // UI bình thường cho việc gửi tin nhắn
                        Column {
                            // Không hiển thị thông báo cho short code có thể trả lời
                            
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
                        }

                        Spacer(modifier = Modifier.height(6.dp))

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
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_tag),
                                    contentDescription = "Đính kèm",
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier.size(20.dp)
                                )
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_micro),
                                    contentDescription = "Microphone",
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier.size(20.dp)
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
                    }
                }
            }
        }

        // Replace existing emoji picker AlertDialog
        // Replace with bottom sheet implementation
        if (showEmojiPicker) {
            ModalBottomSheet(
                onDismissRequest = { showEmojiPicker = false },
                sheetState = rememberModalBottomSheetState(),
                containerColor = Color.White,
                contentColor = Color.Black,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                EmojiPicker(
                    onEmojiSelected = { emoji ->
                        messageText += emoji
                    },
                    onDismiss = { 
                        showEmojiPicker = false 
                    }
                )
            }
        }
        
        // Dialog xác nhận chặn số
        android.util.Log.d("MessageScreen", "=== DIALOG CHECK === showBlockNumberDialog: $showBlockNumberDialog")
        if (showBlockNumberDialog) {
            val phoneNumber = viewModel.phoneNumber.value ?: ""
            AlertDialog(
                onDismissRequest = { showBlockNumberDialog = false },
                title = { 
                    Text(
                        text = "Chặn số điện thoại",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF333333)
                        )
                    )
                },
                text = { 
                    Text(
                        text = "Bạn có chắc chắn muốn chặn số $phoneNumber? Số này sẽ bị chặn trong ứng dụng.",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF666666)
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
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
                                navController.popBackStack()
                            }
                            showBlockNumberDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE53E3E)
                        )
                    ) {
                        Text(
                            text = "Chặn số",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color.White
                            )
                        )
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showBlockNumberDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        )
                    ) {
                        Text(
                            text = "Hủy",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF666666)
                            )
                        )
                    }
                }
            )
        }
        
        // Dialog xác nhận bỏ chặn số
        android.util.Log.d("MessageScreen", "=== UNBLOCK DIALOG CHECK === showUnblockNumberDialog: $showUnblockNumberDialog")
        if (showUnblockNumberDialog) {
            val phoneNumber = viewModel.phoneNumber.value ?: ""
            AlertDialog(
                onDismissRequest = { showUnblockNumberDialog = false },
                title = { 
                    Text(
                        text = "Bỏ chặn số điện thoại",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF333333)
                        )
                    )
                },
                text = { 
                    Text(
                        text = "Bạn có chắc chắn muốn bỏ chặn số $phoneNumber? Số này sẽ có thể gửi tin nhắn lại.",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF666666)
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // Bỏ chặn số trong SharedPreferences database
                            scope.launch {
                                val success = BlockedNumbersManager.removeBlockedNumber(context, phoneNumber)
                                
                                if (success) {
                                    Toast.makeText(context, "Đã bỏ chặn số $phoneNumber", Toast.LENGTH_SHORT).show()
                                    // Cập nhật trạng thái local
                                    isNumberBlocked = false
                                } else {
                                    Toast.makeText(context, "Lỗi khi bỏ chặn số $phoneNumber", Toast.LENGTH_SHORT).show()
                                }
                                
                                // Gửi event để refresh conversation list
                                EventBus.getDefault().post(Events.RefreshConversations())
                            }
                            showUnblockNumberDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF24A85D)
                        )
                    ) {
                        Text(
                            text = "Bỏ chặn",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color.White
                            )
                        )
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showUnblockNumberDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        )
                    ) {
                        Text(
                            text = "Hủy",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF666666)
                            )
                        )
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

@Composable
private fun MessageDefaultSmsWarning(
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
                    text = "Để gửi và nhận tin nhắn, hãy đặt làm SMS mặc định",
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
                        android.util.Log.d("MessageScreen", "SMS default request result: $granted")
                    }
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF24A85D)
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



@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageItem(
    message: Message,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onRetryMessage: (String) -> Unit = {},
    onSetMessageToResend: (String) -> Unit = {},
    onLinkClick: (String) -> Unit = {}
) {
    var isAnimating by remember { mutableStateOf(false) }

    // Animation states
    val animationProgress by animateFloatAsState(
        targetValue = if (isAnimating || selectionMode) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        finishedListener = {
            if (isAnimating && it == 1f) {
                onLongClick() // Kích hoạt chế độ chọn sau khi animation hoàn tất
                isAnimating = false
            }
        })

    // Khác biệt cho tin nhắn gửi và nhận
    val messageOffset = if (message.isSent) {
        (-25 * animationProgress).dp // Tin nhắn gửi đi dịch sang trái
    } else {
        0.dp // Tin nhắn nhận giữ nguyên vị trí
    }

    val messageWidthFraction = 0.64f // Giữ nguyên chiều rộng
    val iconAlpha = animationProgress

    // Reset animation khi chế độ chọn bị tắt
    LaunchedEffect(selectionMode) {
        if (!selectionMode) {
            isAnimating = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (selectionMode && isSelected) Color(0xFFE7E6E6) else Color.Transparent
            )
            .padding(vertical = 4.dp, horizontal = 16.dp)
    ) {
        // Giữ màu bong bóng tin nhắn gốc
        val backgroundColor = if (message.isSent) Color(0xFFDCF8C6) else Color(0xFFF4F4F4)

        val bubbleShape = if (message.isSent) {
            RoundedCornerShape(
                topStart = 20.dp, topEnd = 0.dp, bottomEnd = 20.dp, bottomStart = 20.dp
            )
        } else {
            RoundedCornerShape(
                topStart = 0.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp
            )
        }

        // Nội dung với cách sắp xếp phù hợp cho tin nhắn gửi/nhận
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (message.isSent) {
                        Modifier.offset(x = messageOffset)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (message.isSent && (selectionMode || isAnimating)) {
                        Modifier.padding(end = 4.dp) // Giảm khoảng cách còn 4.dp
                    } else {
                        Modifier
                    }
                ),
            horizontalAlignment = if (message.isSent) Alignment.End else Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .then(
                            if (message.isSent) {
                                Modifier.widthIn(max = 250.dp) // Giới hạn chiều rộng tối đa cho tin nhắn gửi
                            } else {
                                Modifier.fillMaxWidth(messageWidthFraction)
                            }
                        )
                        .background(
                            color = backgroundColor, shape = bubbleShape
                        )
                        .combinedClickable(onClick = {
                            if (selectionMode) {
                                onClick()
                            }
                        }, onLongClick = {
                            if (!selectionMode && !isAnimating) {
                                isAnimating = true
                            }
                        })
                        .padding(12.dp)) {
                    Column {
                        ClickableText(
                            text = createClickableText(message.text) { url ->
                                onLinkClick(url)
                            },
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = fzPoppins,
                                color = if (message.isRead) Color.Black else Color.Gray
                            ),
                            onClick = { offset ->
                                // Xử lý click vào link
                                val annotatedString = createClickableText(message.text) { }
                                annotatedString.getStringAnnotations("url", offset, offset).firstOrNull()?.let { annotation ->
                                    onLinkClick(annotation.item)
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = when (message.simSlot) {
                                        1 -> R.drawable.ic_simcard_1
                                        2 -> R.drawable.ic_simcard_2
                                        else -> R.drawable.ic_simcard_1 // Fallback
                                    }
                                ),
                                contentDescription = "SIM ${message.simSlot}",
                                tint = Color(0xFF9E9E9E),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = formatTimestamp(message.timestamp),
                                fontSize = 12.sp,
                                fontFamily = fzPoppins,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            
            // Hiển thị trạng thái tin nhắn bên dưới với khoảng cách 4dp
            if (message.isSent) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start
                ) {
                    when (message.type) {
                        Telephony.Sms.MESSAGE_TYPE_OUTBOX -> {
                            // Đang gửi
                            Text(
                                text = "Đang gửi...",
                                fontSize = 12.sp,
                                fontFamily = fzPoppins,
                                color = Color(0xFF2196F3), // Màu xanh
                                fontWeight = FontWeight(500)
                            )
                        }
                        Telephony.Sms.MESSAGE_TYPE_FAILED -> {
                            // Chưa được gửi - có thể click để gửi lại
                            Text(
                                text = "Chưa được gửi - Nhấn để thử lại",
                                fontSize = 10.sp,
                                fontFamily = fzPoppins,
                                color = Color(0xFFE53E3E), // Màu đỏ
                                fontWeight = FontWeight(500),
                                modifier = Modifier.clickable {
                                    // Đặt tin nhắn vào input field để gửi lại
                                    onSetMessageToResend(message.id)
                                    onRetryMessage(message.text)
                                }
                            )
                        }
                        Telephony.Sms.MESSAGE_TYPE_SENT -> {
                            // Đã gửi thành công - không hiển thị gì thêm
                        }
                    }
                }
            }
        }

        // Biểu tượng chọn ở vị trí cố định cho cả 2 loại tin nhắn
        if (selectionMode || isAnimating) {
            Image(
                painter = painterResource(id = if (isSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                contentDescription = if (isSelected) "Đã chọn" else "Chưa chọn",
                modifier = Modifier
                    .size(17.dp)
                    .alpha(iconAlpha)
                    .align(Alignment.CenterEnd)
                    .clickable { onClick() })
        }
    }
}

@Composable
private fun SelectionActionItem(
    icon: Int, label: String, modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable { onClick() }) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            tint = Color(0xFF333333),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label, style = TextStyle(
                fontSize = 10.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF333333)
            )
        )
    }
}

@Composable
private fun MessageDropdownMenuItems(
    onItemClick: () -> Unit,
    onBlockNumber: () -> Unit = {},
    onUnblockNumber: () -> Unit = {},
    isNumberBlocked: Boolean = false
) {
    val menuItems = listOf(
        Triple("Thêm liên hệ", R.drawable.ic_add_account, {}),
        Triple("Xem hồ sơ", R.drawable.ic_view_profile, {}),
        Triple("Xóa tin nhắn", R.drawable.ic_remove_2, {}),
        Triple(
            if (isNumberBlocked) "Bỏ chặn số này" else "Chặn số này", 
            R.drawable.ic_spam, 
            if (isNumberBlocked) onUnblockNumber else onBlockNumber
        ),
    )

    menuItems.forEach { (title, icon, action) ->
        DropdownMenuItem(text = {
            Text(
                text = title, style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333)
                )
            )
        }, leadingIcon = {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = title,
                modifier = Modifier.size(16.dp),
                tint = Color(0xFF333333)
            )
        }, onClick = {
            android.util.Log.d("MessageDropdown", "$title clicked")
            when (title) {
                "Chặn số này" -> {
                    android.util.Log.d("MessageDropdown", "Calling onBlockNumber")
                    onBlockNumber()
                }
                "Bỏ chặn số này" -> {
                    android.util.Log.d("MessageDropdown", "Calling onUnblockNumber")
                    onUnblockNumber()
                }
                else -> onItemClick()
            }
        })
    }
}

@Composable
private fun DateSeparator(date: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = Color(0xFFE3E3E3), shape = RoundedCornerShape(size = 100.dp)
                )
                .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = date, style = TextStyle(
                    fontSize = 10.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF606060),
                )
            )
        }
    }
}


