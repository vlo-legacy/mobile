package com.f19.chat.conversation.view.widget

import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import android.provider.Telephony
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationItem(
    conversation: ConversationData,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    selectionMode: Boolean,
    isSelected: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .background(
                color = if (selectionMode && isSelected) UIConstants.colorSelected else Color.Transparent
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    text = if (conversation.contactName != null) {
                        conversation.contactName.take(2).uppercase()
                    } else {
                        conversation.phoneNumber.take(2)
                    },
                    color = Color.White,
                    fontSize = 22.sp,
                )
            }

            if (conversation.unreadCount > 0) {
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

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    fontFamily = fzPoppins,
                    text = conversation.contactName ?: conversation.phoneNumber,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight(600),
                    color = if (conversation.unreadCount > 0) Color(0xFF131313) else Color(0xFF131313)
                )
                Text(
                    fontFamily = fzPoppins,
                    text = formatTimestamp(conversation.timestamp),
                    fontSize = 14.sp,
                    color = if (conversation.unreadCount > 0) Color.Black else Color.Gray
                )
            }
            Text(
                text = conversation.lastMessage,
                fontSize = 14.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight(400),
                color = if (conversation.unreadCount > 0) Color(0xFF131313) else Color(0xFF595959),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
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

fun formatTimestamp(timestamp: Long): String {
    val currentDate = Calendar.getInstance().time
    val messageDate = Date(timestamp)
    val calendar = Calendar.getInstance().apply { time = messageDate }
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val yesterday = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val oneWeekAgo = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -7)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    return when {
        calendar.timeInMillis >= today.timeInMillis -> {
            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
            formatter.format(messageDate)
        }
        calendar.timeInMillis >= yesterday.timeInMillis -> "Hôm qua"
        calendar.timeInMillis >= oneWeekAgo.timeInMillis -> {
            val dayOfWeek = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "Th 2"
                Calendar.TUESDAY -> "Th 3"
                Calendar.WEDNESDAY -> "Th 4"
                Calendar.THURSDAY -> "Th 5"
                Calendar.FRIDAY -> "Th 6"
                Calendar.SATURDAY -> "Th 7"
                Calendar.SUNDAY -> "CN"
                else -> ""
            }
            dayOfWeek
        }
        else -> {
            val formatter = SimpleDateFormat("dd 'thg' M", Locale.getDefault())
            formatter.format(messageDate)
        }
    }
}

fun isDefaultSmsApp(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)!!
        roleManager.isRoleHeld(RoleManager.ROLE_SMS)
    } else {
        val defaultSmsPackage = Telephony.Sms.getDefaultSmsPackage(context)
        defaultSmsPackage == context.packageName
    }
}

