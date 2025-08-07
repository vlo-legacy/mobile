package com.f19.chat.create_message.view.widget

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.chat.create_message.state.ContactModel
import com.f19.chat.create_message.view.getAvatarColor
import com.f19.resource.R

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
                        painter = painterResource(id = R.drawable.ic_phone),
                        contentDescription = "Group",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                isPhoneNumber -> {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_phone),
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
                    painter = painterResource(id = R.drawable.ic_phone),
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
                    painter = painterResource(id = R.drawable.ic_phone),
                    contentDescription = "Spam",
                    tint = Color.Red,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
