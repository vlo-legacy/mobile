package com.f19.general_setting.setting_notification.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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
import com.f19.resource.R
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
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(id = com.f19.l10n.R.string.sn_setting_notification),
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),

                                letterSpacing = 0.25.sp,
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF595959)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    ),
                )
                HorizontalDivider(
                    color = Color(0xfff5f5f5)
                )
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 10.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SettingSection(title = stringResource(id = com.f19.l10n.R.string.sn_call)) {
                SettingToggleRow(
                    title = "Thông báo bằng giọng nói",
                    description = "Tên người gọi sẽ được đọc lớn khi có cuộc gọi\nđến",
                    checked = state.callAnnouncement,
                    onCheckedChange = {
                        viewModel.onEvent(SettingNotificationEvent.ToggleCallAnnouncement(it))
                    }
                )
                Spacer(Modifier.height(5.dp))
                SettingToggleRow(
                    title = "Cuộc gọi bị chặn",
                    description = "Nhận thông báo đẩy từ các cuộc gọi trong danh sách chặn của bạn",
                    checked = state.fullScreenCall,
                    onCheckedChange = {
                        viewModel.onEvent(SettingNotificationEvent.ToggleFullScreenCall(it))
                    }
                )
            }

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
                Spacer(Modifier.height(5.dp))
                SettingToggleRow(
                    title = "Thông báo ai đã tìm kiếm tôi",
                    description = "Nhận thông báo khi ai đó đã tìm kiếm bạn",
                    checked = state.profileViews,
                    onCheckedChange = {
                        viewModel.onEvent(SettingNotificationEvent.ToggleProfileViews(it))
                    }
                )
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
    Column {
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333),

                        )
                )
                Spacer(modifier = Modifier.height(6.dp))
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
            Spacer(Modifier.width(10.dp))
            CustomIOSSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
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