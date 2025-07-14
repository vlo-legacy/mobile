package com.f19.chat.create_message.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.create_message.state.ContactModel
import com.f19.chat.create_message.viewmodel.CreateMessageViewModel
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.constants.DeviceUtils
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMessageScreen(
    navController: NavController,
    viewModel: CreateMessageViewModel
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Top Bar với nút quay lại và TextField tìm kiếm
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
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
                placeholder = { Text("Tìm kiếm tên hoặc số điện thoại") },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(FocusRequester()),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "Search",
                        tint = Color.Gray
                    )
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = Color(0xFFF5F5F5),
                    unfocusedContainerColor = Color(0xFFF5F5F5)
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column {
                // Tiêu đề và danh sách liên hệ
                Text(
                    text = "Tạo nhóm MMS/SMS",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        if (state.searchQuery.isNotEmpty()) {
                            Text(
                                text = "Kết quả tìm kiếm",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Text(
                                text = "Các liên hệ trên Truecaller Chat",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                    items(items = state.contacts) { contact ->
                        ContactItem(
                            contact = contact,
                            isSelected = contact in selectedContacts,
                            onContactClick = { toggleContactSelection(it) }
                        )
                    }
                }

                // Nút "Thêm" để tạo nhóm
                GradientButton(
                    text = "Thêm (${selectedContacts.size})",
                    gradient = Brush.linearGradient(
                        colors = listOf(Color(0xFF24A85D), Color(0xFF6BC090)),
                        start = Offset(0f, 0f),
                        end = Offset(200f, 0f)
                    ),
                    onClick = {
                        if (selectedContacts.isNotEmpty()) {
                            navController.navigate("compose/${selectedContacts.joinToString(separator = ",") { it.phoneNumber }}")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                )
            }
        }
    }
}

@Composable
fun ContactItem(
    contact: ContactModel,
    isSelected: Boolean,
    onContactClick: (ContactModel) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onContactClick(contact) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val firstChar = contact.name.firstOrNull()?.toString() ?: "#"
        val avatarColor = if (contact.isSpam) Color.Red else Color(0xFFe0e0e0)
        val borderColor = if (isSelected) Color(0xFF24A85D) else Color.Transparent

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(avatarColor)
                .border(2.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = firstChar,
                fontWeight = FontWeight.Bold,
                color = if (contact.isSpam) Color.White else Color.Black
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = contact.name,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = contact.phoneNumber,
                color = Color.Gray,
                maxLines = 1
            )
        }

        if (isSelected) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = "Selected",
                tint = Color(0xFF24A85D),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}