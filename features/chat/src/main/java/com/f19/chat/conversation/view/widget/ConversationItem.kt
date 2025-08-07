package com.f19.chat.conversation.view.widget

import com.f19.common.utils.formatTime
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.chat.conversation.data_class.ConversationData
import com.f19.common.utils.UIConstants
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationItem(
    conversation: ConversationData,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    selectionMode: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    // Performance optimizations với remember và derivedStateOf
    val displayName by remember(conversation.contactName, conversation.phoneNumber) {
        derivedStateOf {
            conversation.contactName ?: conversation.phoneNumber
        }
    }

    val avatarText by remember(displayName) {
        derivedStateOf {
            displayName.take(2).uppercase()
        }
    }

    val formattedTime by remember(conversation.timestamp) {
        derivedStateOf {
            formatTime(conversation.timestamp)
        }
    }

    val hasUnread by remember(conversation.unreadCount) {
        derivedStateOf {
            conversation.unreadCount > 0
        }
    }

    val textColor by remember(hasUnread) {
        derivedStateOf {
            if (hasUnread) Color.Black else Color.Gray
        }
    }

    val titleColor by remember(hasUnread) {
        derivedStateOf {
            if (hasUnread) Color.Black.copy(alpha = 0.8f) else Color.Black.copy(alpha = 0.8f)
        }
    }

    val timeColor by remember(hasUnread) {
        derivedStateOf {
            if (hasUnread) Color.Black else Color.Gray
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .background(
                color = if (selectionMode && isSelected) UIConstants.colorSelected else Color.Transparent
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .animateContentSize(
                animationSpec = tween(durationMillis = 300)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(50.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.LightGray, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    fontFamily = fzPoppins,
                    text = avatarText,
                    color = Color.White,
                    fontSize = 22.sp,
                )
            }

            if (hasUnread) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .background(Color(0xFF4CAF50), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        fontFamily = fzPoppins,
                        text = conversation.unreadCount.toString(),
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        fontFamily = fzPoppins,
                        text = displayName,
                        color = titleColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Hiển thị icon pin nếu cuộc trò chuyện được ghim
                    if (conversation.isPinned) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Image(
                            painter = painterResource(id = R.drawable.ic_pin),
                            contentDescription = "Đã ghim",
                            modifier = Modifier.size(16.dp),
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFF1976D2))
                        )
                    }
                }

                Text(
                    fontFamily = fzPoppins,
                    text = formattedTime,
                    color = timeColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                fontFamily = fzPoppins,
                text = conversation.lastMessage,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (selectionMode) {
            Image(
                painter = painterResource(id = if (isSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                contentDescription = null,
                modifier = Modifier
                    .size(17.dp)
                    .clickable { onClick() }
            )
        }
    }
}


