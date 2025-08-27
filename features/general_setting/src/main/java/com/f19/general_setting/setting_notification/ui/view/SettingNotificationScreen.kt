package com.f19.general_setting.setting_notification.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.designsystem.components.switch.CustomIOSSwitch
import com.f19.general_setting.setting_notification.ui.event.SettingNotificationEvent
import com.f19.general_setting.setting_notification.ui.viewmodel.SettingNotificationViewModel
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingNotificationScreen(
    navController: NavController,
    viewModel: SettingNotificationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.sn_setting_notification),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF333333)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SettingSection(title = stringResource(id = com.f19.l10n.R.string.sn_call)) {
                SettingToggleRow(
                    title = "Đọc tên người gọi",
                    description = "Tự động đọc tên người gọi khi có cuộc gọi đến",
                    checked = state.callAnnouncement,
                    onCheckedChange = {
                        viewModel.onEvent(SettingNotificationEvent.ToggleCallAnnouncement(it))
                    }
                )
                Spacer(Modifier.width(20.dp))
                SettingToggleRow(
                    title = "Màn hình đầy đủ",
                    description = "Tự động mở màn hình đầy đủ khi có cuộc gọi đến",
                    checked = state.fullScreenCall,
                    onCheckedChange = {
                        viewModel.onEvent(SettingNotificationEvent.ToggleFullScreenCall(it))
                    }
                )
                Spacer(Modifier.width(20.dp))
//                SettingToggleRow(
//                    title = "Cuộc gọi bị chặn",
//                    description = "Nhận thông báo đầy đủ từ các cuộc gọi trong danh sách chặn của bạn",
//                    checked = state.blockedCalls,
//                    onCheckedChange = {
//                        viewModel.onEvent(SettingNotificationEvent.ToggleBlockedCalls(it))
//                    }
//                )
//                Spacer(Modifier.width(20.dp))
//                SettingToggleRow(
//                    title = "Cuộc gọi bị nhỡ",
//                    description = "Nhận thông báo đầy đủ về cuộc gọi đến bị nhỡ",
//                    checked = state.missedCalls,
//                    onCheckedChange = {
//                        viewModel.onEvent(SettingNotificationEvent.ToggleMissedCalls(it))
//                    }
//                )
            }

//            Spacer(modifier = Modifier.height(16.dp))
//
//            SettingSection(title = "TIN NHẮN") {
//                SettingToggleRow(
//                    title = "Trình nhắn tin thông minh",
//                    description = "Thông báo cho tôi trước ngày đến hạn các hoá đơn, chuyến du lịch hoặc lịch trình sắp tới.",
//                    checked = state.smartMessages,
//                    onCheckedChange = {
//                        viewModel.onEvent(SettingNotificationEvent.ToggleSmartMessages(it))
//                    }
//                )
//            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingSection(title = stringResource(id = com.f19.l10n.R.string.sn_activity_notification)) {
                SettingToggleRow(
                    title = stringResource(id = com.f19.l10n.R.string.sn_title_view_profile),
                    description = stringResource(id = com.f19.l10n.R.string.sn_subtitle_view_profile),
                    checked = state.profileViews,
                    onCheckedChange = {
                        viewModel.onEvent(SettingNotificationEvent.ToggleProfileViews(it))
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
//                SettingToggleRow(
//                    title = "Thông báo nhắc nhở",
//                    description = "Thông báo cho tôi trước ngày đến hạn các hoá đơn, chuyến du lịch hoặc sự kiện.",
//                    checked = state.reminders,
//                    onCheckedChange = {
//                        viewModel.onEvent(SettingNotificationEvent.ToggleReminders(it))
//                    }
//                )
            }
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333),
                    )
                )
                Text(
                    text = description,
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959),
                    )
                )
            }
            Spacer(Modifier.width(5.dp))
            CustomIOSSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
fun SettingSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            text = title,
            style = TextStyle(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF606060),
                )
        )
        Spacer(Modifier.height(10.dp))
        content()
    }
}