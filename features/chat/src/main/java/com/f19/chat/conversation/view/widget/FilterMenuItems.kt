package com.f19.chat.conversation.view.widget

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.conversation.event.ConversationEvent
import com.f19.common.utils.UIConstants
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.resource.R
import fzPoppins

@Composable
 fun FilterMenuItems(
    onItemClick: (ConversationEvent?) -> Unit,
    navController: NavController,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>,
    context: Context
) {
    val menuItems = listOf(
        Triple("Danh sách chặn (sđt)", R.drawable.ic_spam, ConversationEvent.NavigateToListMessageSpam(navController)),
        Triple("Xoá inbox", R.drawable.ic_mesage_inbox, ConversationEvent.MessageDelete(navController)),
        Triple("Tin nhắn đánh dấu sao", R.drawable.ic_mesage_star, ConversationEvent.MessageStar(navController)),
        Triple("Đổi app nhắn tin mặc định", R.drawable.ic_refresh_circle, null),
        Triple("Cuộc trò chuyện lưu trữ", R.drawable.ic_mesage_archive, ConversationEvent.MessageArchive(navController)),
        Triple("Cài đặt khóa trang nhắn tin", R.drawable.ic_lock_2, ConversationEvent.CreatePasswordMessage(navController)),
        Triple("Cài đặt thêm", R.drawable.ic_setting_2, ConversationEvent.SettingMore)
    )

    menuItems.forEach { (title, icon, event) ->
        DropdownMenuItem(
            text = {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = UIConstants.IconTint
                    )
                )
            },
            leadingIcon = {
                Image(
                    painter = painterResource(id = icon),
                    contentDescription = title,
                    modifier = Modifier
                        .size(width = 20.dp, height = 14.dp)
                        .clip(CircleShape)
                )
            },
            onClick = {
                if (title == "Đổi app nhắn tin mặc định") {
                    android.util.Log.d("ConversationScreen", "Đã nhấn 'Đổi app nhắn tin mặc định', mở hộp thoại chọn SMS mặc định")
                    requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                        android.util.Log.d("ConversationScreen", "Kết quả chọn SMS mặc định: $granted")
                    }
                } else {
                    onItemClick(event)
                }
            }
        )
    }
}