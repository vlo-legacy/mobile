package com.f19.general_setting.setting_notification.ui.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.utils.formatDateTime
import com.f19.designsystem.components.switch.CustomIOSSwitch
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.setting_notification.ui.event.SettingNotificationEvent
import com.f19.general_setting.setting_notification.ui.viewmodel.SettingNotificationViewModel
import com.f19.general_setting.viewed_me.ui.event.ViewedMeEvent
import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab
import com.f19.general_setting.viewed_me.ui.viewmodel.ViewedMeViewModel
import com.f19.model.response.Viewer
import com.f19.resource.R
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

@Composable
fun SettingNotificationScreen(
    viewModel: SettingNotificationViewModel = hiltViewModel(),
    navController: NavController,
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Cài đặt thông báo", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        SettingSection(title = "CUỘC GỌI") {
            SettingToggleRow(
                title = "Thông báo bằng giọng nói",
                description = "Tên người gọi sẽ được đọc lên khi có cuộc gọi đến",
                checked = state.voiceAnnouncement,
                onCheckedChange = {
                    viewModel.onEvent(SettingNotificationEvent.ToggleVoiceAnnouncement(it))
                }
            )
            SettingToggleRow(
                title = "Cuộc gọi bị chặn",
                description = "Nhận thông báo đầy đủ từ các cuộc gọi trong danh sách chặn của bạn",
                checked = state.blockedCalls,
                onCheckedChange = {
                    viewModel.onEvent(SettingNotificationEvent.ToggleBlockedCalls(it))
                }
            )
            SettingToggleRow(
                title = "Cuộc gọi bị nhỡ",
                description = "Nhận thông báo đầy về cuộc gọi đến bị nhỡ",
                checked = state.missedCalls,
                onCheckedChange = {
                    viewModel.onEvent(SettingNotificationEvent.ToggleMissedCalls(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingSection(title = "TIN NHẮN") {
            SettingToggleRow(
                title = "Trình nhắn tin thông minh",
                description = "Thông báo cho tôi trước ngày đến hạn các hoá đơn, chuyến du lịch hoặc lịch trình sắp tới.",
                checked = state.smartMessages,
                onCheckedChange = {
                    viewModel.onEvent(SettingNotificationEvent.ToggleSmartMessages(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingSection(title = "THÔNG BÁO HOẠT ĐỘNG") {
            SettingToggleRow(
                title = "Thông báo xem hồ sơ",
                description = "Nhận thông báo khi ai đó xem hồ sơ của bạn",
                checked = state.profileViews,
                onCheckedChange = {
                    viewModel.onEvent(SettingNotificationEvent.ToggleProfileViews(it))
                }
            )
            SettingToggleRow(
                title = "Thông báo nhắc nhở",
                description = "Thông báo cho tôi trước ngày đến hạn các hoá đơn, chuyến du lịch hoặc sự kiện.",
                checked = state.reminders,
                onCheckedChange = {
                    viewModel.onEvent(SettingNotificationEvent.ToggleReminders(it))
                }
            )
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
                Text(text = title, fontWeight = FontWeight.Medium)
                Text(text = description, fontSize = 12.sp, color = Color.Gray)
            }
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
                fontWeight = FontWeight.SemiBold,
                color = Color.Gray
            ),
            modifier = Modifier.padding(vertical = 8.dp)
        )
        content()
    }
}