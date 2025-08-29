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
import com.f19.common.utils.isDefaultSmsApp
import com.f19.resource.R
import fzPoppins

@Composable
 fun FilterMenuItems(
    onItemClick: (ConversationEvent?) -> Unit,
    navController: NavController,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>,
    context: Context
) {
    // Kiểm tra xem app có phải là SMS mặc định không
    val isDefaultSms = isDefaultSmsApp(context)
    
    val menuItems = mutableListOf<Triple<String, Int, ConversationEvent?>>()
    
    // Thêm các menu items cơ bản
    menuItems.add(Triple("Danh sách chặn (sđt)", R.drawable.ic_spam, ConversationEvent.NavigateToListMessageSpam(navController)))
//    menuItems.add(Triple("Xoá inbox", R.drawable.ic_mesage_inbox, ConversationEvent.MessageDelete(navController)))
//    menuItems.add(Triple("Tin nhắn đánh dấu sao", R.drawable.ic_mesage_star, ConversationEvent.MessageStar(navController)))
    
    // Chỉ thêm menu "Đổi app nhắn tin mặc định" nếu app chưa phải là SMS mặc định
    if (!isDefaultSms) {
        menuItems.add(Triple("Đổi app nhắn tin mặc định", R.drawable.ic_refresh_circle, null))
    }
    
    // Thêm các menu items còn lại
//    menuItems.add(Triple("Cuộc trò chuyện lưu trữ", R.drawable.ic_mesage_archive, ConversationEvent.MessageArchive(navController)))
    menuItems.add(Triple("Cài đặt khóa trang nhắn tin", R.drawable.ic_lock_2, ConversationEvent.CreatePasswordMessage(navController)))
    menuItems.add(Triple("Cài đặt thêm", R.drawable.ic_setting_2, ConversationEvent.SettingMore))

    menuItems.forEach { (title, icon, event) ->
        DropdownMenuItem(
            text = {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 14.sp,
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
                        .size(width = 22.dp, height = 16.dp)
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