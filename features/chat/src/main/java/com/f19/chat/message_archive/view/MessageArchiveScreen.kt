package com.f19.chat.message_archive.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.message_archive.data_class.ArchivedItem
import com.f19.chat.message_archive.viewmodel.MessageArchiveViewModel
import com.f19.chat.message_setting.viewmodel.MessageSettingViewModel
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageArchiveScreen(
    navController: NavController,
    viewModel: MessageArchiveViewModel
) {
    val archivedConversations = listOf(
        ArchivedItem(R.drawable.ar, "Quán ăn ngon", "Chị tham khảo menu ạ. Chị chọn...", "4 thg 5"),
        ArchivedItem(R.drawable.ar, "Săn hàng rẻ", "Sản hàng rẻ đã chia sẻ một...", "22 thg 4"),
        ArchivedItem(R.drawable.ar, "Olivo Việt Nam", "Chào bạn mình là nhân viên tư...", "16 thg 2"),
        ArchivedItem(R.drawable.ar, "Green Life", "Dạ vâng ạ", "6 thg")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kho lưu trữ",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp,
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color.White)
        ) {
            archivedConversations.forEach { item ->
                ArchivedItemRow(item = item)
                Divider(color = Color(0xFFF0F0F0), thickness = 1.dp)
            }
        }
    }
}
@Composable
fun ArchivedItemRow(item: ArchivedItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = item.avatarRes),
            contentDescription = "Avatar",
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(56.dp)) // Đảm bảo ảnh cũng bo tròn theo border
                .background(Color.White)         // Nền trắng bên trong
                .border(1.dp, Color(0x1A000000), RoundedCornerShape(56.dp)) // Viền nhẹ
                .padding(2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = item.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.Black,
                maxLines = 1
            )
            Text(
                text = item.lastMessage,
                fontSize = 12.sp,
                color = Color.Gray,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = item.time,
                fontSize = 11.sp,
                color = Color.Gray
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_mesage_archive),
                contentDescription = "Delete",
                modifier = Modifier
                    .size(12.dp)
                    .clickable {
                        // TODO: xử lý xoá
                    },
                tint = Color.Gray
            )
        }
    }
}

