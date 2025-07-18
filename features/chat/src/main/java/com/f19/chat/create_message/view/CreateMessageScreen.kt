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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMessageScreen(
    navController: NavController,
    viewModel: CreateMessageViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var selectedContacts by remember { mutableStateOf(setOf<ContactModel>()) }

    fun toggleContactSelection(contact: ContactModel) {
        selectedContacts = if (contact in selectedContacts) {
            selectedContacts - contact
        } else {
            selectedContacts + contact
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Status bar spacing
        Spacer(modifier = Modifier.height(DeviceUtils.statusBarHeight() + 11.dp))
        
        // Header bar with back button and search field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            TextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = {
                    Text(
                        "Tìm kiếm tên hoặc số điện thoại",
                        color = Color(0xFF999999),
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "Search",
                        tint = Color(0xFF666666),
                        modifier = Modifier.size(20.dp)
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp)),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFFF5F5F5),
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                ),
                textStyle = TextStyle(fontSize = 14.sp)
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))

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
                        isSpecial = true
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
                                // TODO: Handle calling or messaging this number
                                navController.navigate("compose/${state.searchQuery}")
                            },
                            isPhoneNumber = true
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (state.searchQuery.isNotEmpty()) "Kết quả tìm kiếm"
                        else "Các liên hệ trên Truecaller Chat",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF666666)
                        ),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(state.contacts) { contact ->
                    ContactItem(
                        contact = contact,
                        isSelected = contact in selectedContacts,
                        onContactClick = { toggleContactSelection(it) }
                    )
                }
            }
        }
    }
}

// Tạo màu avatar ngẫu nhiên từ ký tự đầu
fun getAvatarColor(name: String): Color {
    val colors = listOf(
        Color(0xFFB3E5FC), // Light Blue
        Color(0xFFC8E6C9), // Light Green  
        Color(0xFFFFE0B2), // Light Orange
        Color(0xFFF8BBD9), // Light Pink
        Color(0xFFE1BEE7), // Light Purple
        Color(0xFFFFCDD2), // Light Red
        Color(0xFFDCEDC8), // Light Lime
        Color(0xFFD7CCC8), // Light Brown
        Color(0xFFF0F4C3), // Light Yellow
        Color(0xFFE0E0E0)  // Light Gray
    )
    val index = (name.firstOrNull()?.code ?: 0) % colors.size
    return colors[index]
}

@Composable
fun ContactItem(
    contact: ContactModel,
    isSelected: Boolean,
    onContactClick: (ContactModel) -> Unit,
    isSpecial: Boolean = false,
    isPhoneNumber: Boolean = false
) {
    val avatarColor = if (contact.isSpam) Color.Red else getAvatarColor(contact.name)
    val borderColor = if (isSelected) Color(0xFF24A85D) else Color.Transparent
    val firstChar = contact.name.firstOrNull()?.toString()?.uppercase() ?: "#"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onContactClick(contact) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isSpecial -> Color(0xFF2196F3)
                        isPhoneNumber -> Color(0xFF4CAF50)
                        else -> avatarColor
                    }
                )
                .border(
                    width = if (isSelected) 2.dp else 0.dp,
                    color = borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                isSpecial -> {
                    Icon(
                        painter = painterResource(id = R.drawable.user),
                        contentDescription = "User",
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
                        text = firstChar,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = if (contact.isSpam) Color.White else Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = if (isPhoneNumber) contact.name else contact.name,
                style = TextStyle(
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color.Black
                ),
                maxLines = 1
            )
            if (contact.phoneNumber.isNotBlank()) {
                Text(
                    text = if (isPhoneNumber) contact.phoneNumber else contact.phoneNumber,
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    ),
                    maxLines = 1
                )
            }
        }

        if (isSelected && !isSpecial && !isPhoneNumber) {
            Icon(
                painter = painterResource(id = R.drawable.tich),
                contentDescription = "Selected",
                tint = Color(0xFF24A85D),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
