import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.provider.Telephony
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.chat.conversation.data_class.Seg
import com.f19.chat.conversation.view.widget.ConversationItem
import com.f19.chat.conversation.view.widget.isDefaultSmsApp
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    navController: NavController,
    viewModel: ConversationViewModel = hiltViewModel()
) {
    val conversations by viewModel.conversations.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val selectedSeg by viewModel.selectedSeg.collectAsState()
    val hasSmsPermission by viewModel.hasSmsPermission.collectAsState()
    val isMessageLockEnabled by viewModel.isMessageLockEnabled.collectAsState()
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(!hasSmsPermission) }
    var filterMenu by remember { mutableStateOf(false) }
    var showPasscodeDialog by remember { mutableStateOf(isMessageLockEnabled && !isAuthenticated) }
    var passcodeInput by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf<String?>(null) }
    var showLockSettingDialog by remember { mutableStateOf(false) }
    var newPasscode by remember { mutableStateOf("") }
    var confirmPasscode by remember { mutableStateOf("") }
    var lockSettingError by remember { mutableStateOf<String?>(null) }

    // Launcher cho yêu cầu quyền
    val requestPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        android.util.Log.d("ConversationScreen", "Permissions result: $permissions")
        viewModel.updatePermissionStatus()
        showPermissionDialog = !permissions.all { it.value }
        if (permissions.all { it.value }) viewModel.loadConversations()
    }

    // Launcher cho yêu cầu SMS mặc định
    val smsRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val isDefault = result.resultCode == Activity.RESULT_OK
        android.util.Log.d("ConversationScreen", "SMS default status: $isDefault")
    }

    // Launcher cho yêu cầu thông báo
    val notificationSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    // Launcher cho yêu cầu tối ưu hóa pin
    val batteryOptimizationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    // Log khi danh sách hội thoại thay đổi
    LaunchedEffect(conversations) {
        android.util.Log.d(
            "ConversationScreen",
            "Conversations updated: ${conversations.size} items, " +
                    "threadIds=${conversations.map { it.threadId to it.lastMessage }}"
        )
    }

    // Log khi phân đoạn thay đổi
    LaunchedEffect(selectedSeg) {
        android.util.Log.d("ConversationScreen", "Selected segment changed: $selectedSeg")
    }

    // Kiểm tra trạng thái khóa
    LaunchedEffect(isMessageLockEnabled, isAuthenticated) {
        showPasscodeDialog = isMessageLockEnabled && !isAuthenticated
        android.util.Log.d(
            "ConversationScreen",
            "Lock enabled: $isMessageLockEnabled, Authenticated: $isAuthenticated, Show dialog: $showPasscodeDialog"
        )
    }

    // Kiểm tra quyền
    LaunchedEffect(hasSmsPermission) {
        if (!hasSmsPermission) {
            android.util.Log.d("ConversationScreen", "Requesting permissions")
            requestPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.RECEIVE_SMS,
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.RECEIVE_MMS,
                    Manifest.permission.POST_NOTIFICATIONS
                )
            )
        } else {
            android.util.Log.d("ConversationScreen", "Permissions granted, loading conversations")
            viewModel.loadConversations()
        }
    }

    // Dialog nhập mã khóa
    if (showPasscodeDialog && isMessageLockEnabled) {
        AlertDialog(
            onDismissRequest = { /* Không cho phép đóng dialog */ },
            title = { Text("Nhập mã khóa") },
            text = {
                Column {
                    Text("Vui lòng nhập mã để xem tin nhắn.")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = passcodeInput,
                        onValueChange = { passcodeInput = it },
                        label = { Text("Mã") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = passcodeError != null,
                        supportingText = passcodeError?.let { { Text(it, color = Color.Red) } }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onEvent(ConversationEvent.VerifyPasscode(passcodeInput))
                        if (isAuthenticated) {
                            showPasscodeDialog = false
                            passcodeError = null
                            passcodeInput = ""
                            android.util.Log.d("ConversationScreen", "Passcode verified successfully")
                        } else {
                            passcodeError = "Mã không đúng"
                            android.util.Log.d("ConversationScreen", "Passcode verification failed")
                        }
                    }
                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        (context as? Activity)?.finish()
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // Dialog cài đặt khóa
    if (showLockSettingDialog) {
        AlertDialog(
            onDismissRequest = { showLockSettingDialog = false },
            title = { Text("Cài đặt khóa màn hình tin nhắn") },
            text = {
                Column {
                    Text("Nhập mã mới (4-6 chữ số) hoặc tắt khóa.")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = newPasscode,
                        onValueChange = { newPasscode = it },
                        label = { Text("Mã mới") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = lockSettingError != null
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = confirmPasscode,
                        onValueChange = { confirmPasscode = it },
                        label = { Text("Xác nhận mã") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = lockSettingError != null,
                        supportingText = lockSettingError?.let { { Text(it, color = Color.Red) } }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.onEvent(ConversationEvent.DisableMessageLock)
                            showLockSettingDialog = false
                            newPasscode = ""
                            confirmPasscode = ""
                            lockSettingError = null
                        }
                    ) {
                        Text("Tắt khóa")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPasscode.length in 4..6 && newPasscode == confirmPasscode) {
                            viewModel.onEvent(ConversationEvent.EnableMessageLock(newPasscode))
                            showLockSettingDialog = false
                            newPasscode = ""
                            confirmPasscode = ""
                            lockSettingError = null
                        } else {
                            lockSettingError = if (newPasscode.length !in 4..6) {
                                "Mã phải có 4-6 chữ số"
                            } else {
                                "Mã xác nhận không khớp"
                            }
                        }
                    }
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showLockSettingDialog = false
                        newPasscode = ""
                        confirmPasscode = ""
                        lockSettingError = null
                    }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // Chỉ hiển thị nội dung nếu đã xác thực hoặc khóa không bật
    if (!isMessageLockEnabled || isAuthenticated) {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { /* TODO: Xử lý tạo tin nhắn mới */ },
                    shape = CircleShape,
                    containerColor = Color(0xff24A85D),
                    modifier = Modifier.size(51.dp),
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
                    .background(Color.White)
            ) {
                TopAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    title = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .background(Color(0xFFFFFFFF), RoundedCornerShape(8.dp))
                        ) {
                            listOf(
                                Seg.INBOX to "Hộp thư đến",
                                Seg.UNREAD to "Chưa đọc",
                                Seg.OTP to "OTP",
                                Seg.BLOCKED to "Chặn"
                            ).forEach { (seg, label) ->
                                val isSelected = seg == selectedSeg
                                val conversationCount = when (seg) {
                                    Seg.INBOX -> conversations.count { !it.isBlocked || it.lastMessage.contains("OTP", ignoreCase = true) }
                                    Seg.UNREAD -> conversations.count { it.unreadCount > 0 && !it.isBlocked }
                                    Seg.OTP -> conversations.count { it.lastMessage.contains("OTP", ignoreCase = true) && !it.isBlocked }
                                    Seg.BLOCKED -> conversations.count { it.isBlocked }
                                }

                                FilterChip(
                                    border = null,
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.onSegmentChange(seg)
                                    },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = label,
                                                style = TextStyle(
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight(400),
                                                    color = if (isSelected) Color.White else Color.Black
                                                )
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = if (isSelected) Color(0xFF6BC090) else Color(0xFFBEBEBE),
                                                        shape = CircleShape
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = conversationCount.toString(),
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(50.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF24A85D),
                                        containerColor = Color(0xFFEFEFEF)
                                    ),
                                    modifier = Modifier
                                        .padding(vertical = 4.dp)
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

                if (!hasSmsPermission) {
                    Text(
                        text = "Vui lòng cấp quyền đọc SMS để xem danh sách hội thoại.",
                        modifier = Modifier.padding(16.dp)
                    )
                } else if (hasSmsPermission && !isDefaultSmsApp(context)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Không có quyền SMS mặc định. Một số tính năng có thể bị hạn chế.",
                            color = Color.Red,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Button(
                            onClick = {
                                requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                                    android.util.Log.d("ConversationScreen", "SMS default request result: $granted")
                                }
                            }
                        ) {
                            Text("Đặt làm ứng dụng SMS mặc định")
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                notificationSettingsLauncher.launch(intent)
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Cài đặt thông báo")
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            Button(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                                    intent.data = Uri.parse("package:${context.packageName}")
                                    batteryOptimizationLauncher.launch(intent)
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Tắt tối ưu hóa pin")
                            }
                        }
                    }
                } else {
                    if (isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (error != null) {
                        Text(
                            text = error ?: "Lỗi không xác định",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Red
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            items(conversations, key = { it.threadId }) { conversation ->
                                Column {
                                    ConversationItem(
                                        conversation = conversation,
                                        onClick = {
                                            val threadIdString = conversation.threadId.toString()
                                            val route = "message/$threadIdString"
                                            navController.navigate(route)
                                        },
                                        onLongClick = { /* TODO: Xử lý long click */ },
                                        selectionMode = false,
                                        isSelected = false
                                    )
                                    Divider(
                                        color = Color(0x0A000000),
                                        thickness = 1.dp,
                                        modifier = Modifier.fillMaxWidth()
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
}