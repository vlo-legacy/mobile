package com.f19.chat.conversation.view.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.chat.conversation.state.ConversationState
import com.f19.chat.conversation.viewmodel.ConversationViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiSelectTopBar(
    state: ConversationState,
    viewModel: ConversationViewModel,
    onDeleteClick: () -> Unit,
    onMarkAsReadClick: () -> Unit,
    onBlockNumbers: () -> Unit,
    onUnblockNumbers: () -> Unit,
    onPinConversations: () -> Unit,
    onUnpinConversations: () -> Unit,
    isInBlockedTab: Boolean = false
) {
    val allSelected = state.selectedItems.size == state.conversations.size
    TopAppBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 10.dp),
        title = {
            Text(
                text = "${state.selectedItems.size} mục",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fzPoppins,
                color = Color.Black
            )
        },
        navigationIcon = {
            IconButton(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .size(20.dp), onClick = {
                    viewModel.onEvent(ConversationEvent.ToggleSelectionMode)
                }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "Đóng",
                    tint = Color.Black
                )
            }
        },
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kiểm tra xem tất cả cuộc trò chuyện được chọn có đều đã ghim không
                val allSelectedArePinned = state.selectedItems.isNotEmpty() && 
                    state.selectedItems.all { threadId ->
                        state.conversations.find { it.threadId == threadId }?.isPinned == true
                    }
                
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Ghim/Bỏ ghim clicked")
                        if (allSelectedArePinned) {
                            onUnpinConversations()
                        } else {
                            onPinConversations()
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pin_2),
                        contentDescription = if (allSelectedArePinned) "Bỏ ghim" else "Ghim",
//                        tint = if (allSelectedArePinned) Color(0xFF1976D2) else Color.Black
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Đánh dấu đã đọc clicked")
                        onMarkAsReadClick()
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_message_notif),
                        contentDescription = "Đánh dấu đã đọc",
                        tint = Color.Black
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Chặn/Bỏ chặn clicked")
                        if (isInBlockedTab) {
                            onUnblockNumbers()
                        } else {
                            onBlockNumbers()
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_spam),
                        contentDescription = if (isInBlockedTab) "Bỏ chặn" else "Chặn",
                        tint = Color.Black
                    )
                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        android.util.Log.d("MultiSelectTopBar", "Chuyển clicked")
                        onDeleteClick()
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_remove_2),
                        contentDescription = "Chuyển",
                        tint = Color.Black
                    )
                }
//                IconButton(
//                    modifier = Modifier
//                        .padding(horizontal = 3.dp)
//                        .size(24.dp),
//                    onClick = {
//                        android.util.Log.d("MultiSelectTopBar", "Archive")
//                        onDeleteClick()
//                    }
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_archive),
//                        contentDescription = "Lưu trữ",
//                        tint = Color.Black
//                    )
//                }
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(24.dp),
                    onClick = {
                        if (!allSelected) {
                            viewModel.onEvent(ConversationEvent.SelectAllItems)
                        } else {
                            viewModel.onEvent(ConversationEvent.DeselectAllItems)
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(id = if (allSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                        contentDescription = if (allSelected) "Bỏ chọn tất cả" else "Chọn tất cả",
                        tint = if (!allSelected) Color.Black else Color(0xFF24A85D)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color.Black,
            navigationIconContentColor = Color.Black,
            actionIconContentColor = Color.Black
        )
    )
}