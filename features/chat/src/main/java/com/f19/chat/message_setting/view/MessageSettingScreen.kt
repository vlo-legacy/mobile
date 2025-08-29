package com.f19.chat.message_setting.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.chat.message_setting.event.MessageSettingEvent
import com.f19.chat.message_setting.viewmodel.MessageSettingViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageSettingScreen(
    navController: NavController,
    viewModel: MessageSettingViewModel,
) {
    val items = listOf(
//        Pair("Cuộc trò chuyện lưu trữ", R.drawable.ic_mesage_archive),
//        Pair("Tin nhắn đánh dấu sao", R.drawable.ic_mesage_star),
        Pair("Khóa trang nhắn tin", R.drawable.ic_lock_2),
//        Pair("Xóa tin nhắn", R.drawable.ic_mesage_inbox)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Cài đặt tin nhắn",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            letterSpacing = 0.25.sp,
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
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
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {

//            // --- Box cảnh báo SMS mặc định ---
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .border(1.dp, Color(0xFF24A85D), RoundedCornerShape(14.dp))
//                    .padding(start = 20.dp, top = 10.dp, end = 20.dp, bottom = 10.dp)
//            ) {
//                Column {
//                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        Icon(
//                            Icons.Default.CheckCircle,
//                            contentDescription = null,
//                            tint = Color(0xFF4CAF50),
//                            modifier = Modifier.size(16.dp)
//                        )
//                        Spacer(modifier = Modifier.width(8.dp))
//                        Text(
//                            text = "Để tự động chặn tin nhắn spam",
//                            style = TextStyle(
//                                fontSize = 12.sp,
//                                lineHeight = 18.sp,
//                                fontWeight = FontWeight.Normal,
//                                color = Color(0xFF000000),
//                                letterSpacing = 0.2.sp,
//                            )
//                        )
//                    }
//                    Spacer(modifier = Modifier.height(8.dp))
//                    Text(
//                        "Đặt VLO làm ứng dụng SMS mặc định",
//                        style = TextStyle(
//                            fontSize = 12.sp,
//                            lineHeight = 17.04.sp,
//                            fontWeight = FontWeight.Bold,
//                            color = Color(0xFFFE8310),
//                            letterSpacing = 0.2.sp,
//                        ),
//                        modifier = Modifier
//                            .padding(start = 24.dp)
//                            .clickable {
//                                viewModel.onEvent(MessageSettingEvent.RequestDefaultSmsApp)
//                            }
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(17.dp))

            // --- Danh sách các mục cài đặt ---
            Column {
                items.forEachIndexed { index, item ->
                    SettingItem(
                        label = item.first,
                        iconRes = item.second,
                        iconTint = Color.Black,
                        backgroundColor = Color.Transparent
                    ) {
                        when (item.first) {
                            "Cuộc trò chuyện lưu trữ" -> {
                                viewModel.onEvent(MessageSettingEvent.OpenArchivedConversations(navController))
                            }
//                            "Tin nhắn đánh dấu sao" -> {
//                                viewModel.onEvent(MessageSettingEvent.OpenStarredMessages(navController))
//                            }
                            "Khóa trang nhắn tin" -> {
                                viewModel.onEvent(MessageSettingEvent.OpenMessageLock(navController))
                            }
//                            "Xóa tin nhắn" -> {
//                                viewModel.onEvent(MessageSettingEvent.OpenDeleteMessages(navController))
//                            }
                        }
                    }

                    if (index != items.lastIndex) {
                        Divider(
                            color = Color(0xFFF6F5F5),
                            thickness = 1.dp,
                            modifier = Modifier.padding(start = 56.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingItem(
    label: String,
    iconRes: Int,
    iconTint: Color = Color.Unspecified,
    backgroundColor: Color = Color.Transparent,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(vertical = 18.dp, horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            colorFilter = if (iconTint != Color.Unspecified) ColorFilter.tint(iconTint) else null
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight.Normal,
                color = Color.Black
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        Image(
            painter = painterResource(id = R.drawable.ic_arrow_right),
            contentDescription = label,
            modifier = Modifier.size(16.dp),
            colorFilter = if (iconTint != Color.Unspecified) ColorFilter.tint(iconTint) else null
        )
    }
}