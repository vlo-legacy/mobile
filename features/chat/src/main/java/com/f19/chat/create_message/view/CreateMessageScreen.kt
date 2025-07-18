package com.f19.chat.create_message.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.navigation.NavController
import com.f19.chat.create_message.state.ContactModel
import com.f19.chat.create_message.viewmodel.CreateMessageViewModel
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R
import com.f19.designsystem.R as DesignSystemR
import androidx.hilt.navigation.compose.hiltViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CreateMessageScreen(
    navController: NavController,
    viewModel: CreateMessageViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var selectedContacts by remember { mutableStateOf(setOf<ContactModel>()) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Header với spacing phù hợp StatusBar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(top = DeviceUtils.statusBarHeight() + 11.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }

            // Search field
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("Tìm kiếm", color = Color.Gray) },
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF24A85D),
                    unfocusedBorderColor = Color.LightGray
                ),
                shape = RoundedCornerShape(8.dp),
                singleLine = true
            )
        }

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

                items(state.contacts) { contact ->
                    ContactItem(
                        contact = contact,
                        isSelected = contact in selectedContacts,
                        onContactClick = { 
                            if (selectedContacts.isNotEmpty()) {
                                // Đang trong mode chọn nhiều contact để tạo nhóm
                                toggleContactSelection(it) 
                            } else {
                                // Click đơn lẻ → sử dụng ViewModel để handle navigation
                                android.util.Log.d("CreateMessageScreen", "Contact clicked: ${contact.name} - ${contact.phoneNumber}")
                                viewModel.navigateToConversation(contact.phoneNumber)
                            }
                        },
                        onLongClick = {
                            // Long press để bắt đầu mode chọn nhiều
                            toggleContactSelection(contact)
                        }
                    )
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
                .size(50.dp)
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
                        modifier = Modifier.size(24.dp)
                    )
                }
                isPhoneNumber -> {
                    Icon(
                        painter = painterResource(id = DesignSystemR.drawable.ic_phone),
                        contentDescription = "Phone",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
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
