package com.f19.chat.create_message.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.create_message.state.ContactModel
import com.f19.chat.create_message.viewmodel.CreateMessageViewModel
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import com.f19.designsystem.R as DesignSystemR
import androidx.hilt.navigation.compose.hiltViewModel
import kotlin.math.abs
import kotlinx.coroutines.launch
import com.f19.call.model.contacts.Contact

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CreateMessageScreen(
    navController: NavController,
    viewModel: CreateMessageViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var selectedContacts by remember { mutableStateOf(setOf<ContactModel>()) }
    var isNumericKeyboard by remember { mutableStateOf(true) } // Bắt đầu với bàn phím số
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    // Hàm xử lý chọn liên hệ
    fun toggleContactSelection(contact: ContactModel) {
        selectedContacts = if (contact in selectedContacts) {
            selectedContacts - contact
        } else {
            selectedContacts + contact
        }
    }

    // Listen for navigation events
    val navigationThreadId by viewModel.navigationThreadId.collectAsState()
    
    LaunchedEffect(navigationThreadId) {
        navigationThreadId?.let { threadId ->
            android.util.Log.d("CreateMessageScreen", "Navigating to conversation with threadId: $threadId")
            navController.navigate("message/$threadId")
            viewModel.resetNavigationState()
            viewModel.resetNewConversationPhone()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Search field
                        TextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            placeholder = { 
                                Text(
                                    text = "Tìm kiếm tên hoặc số điện thoại",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    softWrap = false,
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight(400),
                                        color = Color(0x66000000)
                                    )
                                ) 
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            viewModel.onSearchQueryChange("")
                                        }
                                    ) {
                                        Icon(
                                            painter = painterResource(id = com.f19.designsystem.R.drawable.icon_close),
                                            contentDescription = "Clear text",
                                            tint = Color(0xFF666666)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                                .focusRequester(focusRequester),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(4.dp),
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF333333)
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (isNumericKeyboard) KeyboardType.Number else KeyboardType.Text
                            )
                        )

                        Image(
                            painter = painterResource(
                                id = if (isNumericKeyboard) R.drawable.ic_keypad else R.drawable.ic_keyboard_2
                            ),
                            contentDescription = if (isNumericKeyboard) "Numeric keyboard" else "Text keyboard",
                            contentScale = ContentScale.Fit,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.Black),
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { 
                                    isNumericKeyboard = !isNumericKeyboard
                                    // If TextField is focused, hide and show keyboard to apply new type
                                    keyboardController?.hide()
                                    // Small delay to ensure keyboard hides before showing again
                                    scope.launch {
                                        kotlinx.coroutines.delay(100)
                                        focusRequester.requestFocus()
                                        keyboardController?.show()
                                    }
                                }
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF333333)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF24A85D))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    item {
                        // Mục "Tạo nhóm MMS/SMS"
                        ContactItem(
                            contact = ContactModel(
                                name = "Tạo nhóm MMS/SMS",
                                phoneNumber = "",
                                isSpam = false
                            ),
                            isSelected = false,
                            onContactClick = { /* TODO: Handle group creation */ },
                            isSpecial = true,
                            onLongClick = null // Special items không support long click
                        )
                    }

                    // Hiển thị số điện thoại được nhập làm item sau "Tạo nhóm MMS/SMS"
                    if (state.searchQuery.isNotBlank() && state.searchQuery.all { it.isDigit() || it == '+' || it == ' ' || it == '-' }) {
                        item {
                            ContactItem(
                                contact = ContactModel(
                                    name = state.searchQuery,
                                    phoneNumber = state.searchQuery,
                                    isSpam = false
                                ),
                                isSelected = false,
                                onContactClick = { 
                                    // Sử dụng ViewModel để handle navigation
                                    android.util.Log.d("CreateMessageScreen", "Phone number clicked: ${state.searchQuery}")
                                    viewModel.navigateToConversation(state.searchQuery)
                                },
                                isPhoneNumber = true,
                                onLongClick = null // Phone number items không support long click
                            )
                        }
                    }

                    // Hiển thị tất cả matching contacts từ danh bạ
                    if (state.matchingContacts.isNotEmpty()) {
                        if (state.searchQuery.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Danh bạ",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFFA1A1A1)
                                    ),
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                        
                        items(state.matchingContacts) { contact ->
                            ContactSearchItem(
                                contact = contact,
                                onContactClick = { 
                                    // Lấy số điện thoại đầu tiên để navigate
                                    val phoneNumber = contact.phoneNumbers.firstOrNull()?.value ?: ""
                                    if (phoneNumber.isNotEmpty()) {
                                        android.util.Log.d("CreateMessageScreen", "Contact clicked: ${contact.name} - $phoneNumber")
                                        viewModel.navigateToConversation(phoneNumber)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactItem(
    contact: ContactModel,
    isSelected: Boolean,
    onContactClick: (ContactModel) -> Unit,
    isSpecial: Boolean = false,
    isPhoneNumber: Boolean = false,
    onLongClick: ((ContactModel) -> Unit)? = null
) {
    val avatarColor = if (contact.isSpam) Color.Red else getAvatarColor(contact.name)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onContactClick(contact) },
                onLongClick = if (onLongClick != null) {
                    { onLongClick(contact) }
                } else null
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar hoặc icon đặc biệt
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isSpecial -> Color(0xFF1976D2) // Màu xanh cho "Tạo nhóm"
                        isPhoneNumber -> Color(0xFF24A85D) // Màu xanh lá cho số điện thoại
                        else -> avatarColor
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                isSpecial -> {
                    Icon(
                        painter = painterResource(id = DesignSystemR.drawable.ic_phone),
                        contentDescription = "Group",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                isPhoneNumber -> {
                    Icon(
                        painter = painterResource(id = DesignSystemR.drawable.ic_phone),
                        contentDescription = "Phone",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                else -> {
                    Text(
                        text = contact.name.firstOrNull()?.uppercase() ?: "?",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Thông tin liên hệ
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = if (isSpecial) contact.name else contact.name,
                fontWeight = if (isSpecial) FontWeight.Bold else FontWeight.Medium,
                fontSize = 16.sp,
                color = if (isSpecial) Color(0xFF1976D2) else Color.Black
            )
            if (!isSpecial && contact.phoneNumber.isNotEmpty()) {
                Text(
                    text = contact.phoneNumber,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        // Icon trạng thái
        when {
            isSelected -> {
                Icon(
                    painter = painterResource(id = DesignSystemR.drawable.ic_phone),
                    contentDescription = "Selected",
                    tint = Color(0xFF24A85D),
                    modifier = Modifier.size(24.dp)
                )
            }
            contact.isTrueCallerContact -> {
                Icon(
                    painter = painterResource(id = R.drawable.ic_phone),
                    contentDescription = "TrueCaller",
                    modifier = Modifier.size(20.dp)
                )
            }
            contact.isSpam -> {
                Icon(
                    painter = painterResource(id = DesignSystemR.drawable.ic_phone),
                    contentDescription = "Spam",
                    tint = Color.Red,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactSearchItem(
    contact: Contact,
    onContactClick: (Contact) -> Unit
) {
    val avatarColor = getAvatarColor(contact.name)
    val phoneNumber = contact.phoneNumbers.firstOrNull()?.value ?: ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onContactClick(contact) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(avatarColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact.name.firstOrNull()?.uppercase() ?: "?",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Thông tin liên hệ
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = contact.name,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = Color.Black
            )
            if (phoneNumber.isNotEmpty()) {
                Text(
                    text = phoneNumber,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

// Hàm tạo màu avatar đa dạng
@Composable
fun getAvatarColor(name: String): Color {
    val colors = listOf(
        Color(0xFF1976D2), // Blue
        Color(0xFF388E3C), // Green
        Color(0xFFE91E63), // Pink
        Color(0xFFFF9800), // Orange
        Color(0xFF9C27B0), // Purple
        Color(0xFF00ACC1), // Cyan
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF607D8B), // Blue Grey
        Color(0xFF3F51B5)  // Indigo
    )
    return colors[abs(name.hashCode()) % colors.size]
}
