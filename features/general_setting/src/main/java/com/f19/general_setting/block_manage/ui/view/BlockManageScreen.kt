package com.f19.general_setting.block_manage.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.block_manage.ui.view.widget.CustomIOSSwitch
import com.f19.general_setting.block_manage.ui.viewmodel.BlockManageViewModel
import com.f19.resource.R
import android.util.Log

@Composable
fun BlockManageScreen(
    navController: NavController,
    viewModel: BlockManageViewModel
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getBlockSetting()
    }
    // Log để kiểm tra giá trị state
    LaunchedEffect(state.settingBlockResponse) {
        Log.d("BlockManageScreen", "blockNonContacts: ${state.settingBlockResponse?.data?.blockNonContacts}")
        Log.d("BlockManageScreen", "blockForeignNumbers: ${state.settingBlockResponse?.data?.blockForeignNumbers}")
        Log.d("BlockManageScreen", "blockUnknownNumbers: ${state.settingBlockResponse?.data?.blockUnknownNumbers}")
    }

    // Sử dụng LoadingOverlay để hiển thị trạng thái tải hoặc khi dữ liệu chưa sẵn sàng
    if (state.isLoading || state.settingBlockResponse == null) {
        LoadingOverlay(isLoading = true, title = "Đang tải...") {}
    } else {
        LoadingOverlay(isLoading = false, title = "Đang tải...") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFFFFFF))
            ) {
                Spacer(modifier = Modifier.height(DeviceUtils.statusBarHeight() + 11.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFFFF))
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFFFFF))
                            .padding(horizontal = 8.dp)
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clickable { navController.popBackStack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.arrow_back),
                                contentDescription = "Back",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Cài đặt chặn",
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),
                                letterSpacing = 0.25.sp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(19.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item(key = "auto_block_section") {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .border(
                                    width = 1.dp,
                                    color = Color(0x1A000000),
                                    shape = RoundedCornerShape(size = 12.dp)
                                )
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    text = "Chặn tự động",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF7A7A7A)
                                    )
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Số không có trong danh bạ",
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF131313)
                                        )
                                    )
                                    CustomIOSSwitch(
                                        checked = state.settingBlockResponse?.data?.blockNonContacts ?: false,
                                        onCheckedChange = { enabled ->
                                            viewModel.onEvent(BlockManageEvent.BlockNonContactsClicked(enabled))
                                        }
                                    )
                                }
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Chặn số nước ngoài",
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF131313)
                                        )
                                    )
                                    CustomIOSSwitch(
                                        checked = state.settingBlockResponse?.data?.blockForeignNumbers ?: false,
                                        onCheckedChange = { enabled ->
                                            viewModel.onEvent(BlockManageEvent.BlockForeignNumbersClicked(enabled))
                                        }
                                    )
                                }
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Chặn số không xác định",
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF131313)
                                        )
                                    )
                                    CustomIOSSwitch(
                                        checked = state.settingBlockResponse?.data?.blockUnknownNumbers ?: false,
                                        onCheckedChange = { enabled ->
                                            viewModel.onEvent(BlockManageEvent.BlockUnknownNumbersClicked(enabled))
                                        }
                                    )
                                }
                            }
                        }
                    }
                    item(key = "spacer_1") { Spacer(modifier = Modifier.height(17.dp)) }
                    item(key = "advanced_block_section") {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .border(
                                    width = 1.dp,
                                    color = Color(0x1A000000),
                                    shape = RoundedCornerShape(size = 12.dp)
                                )
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column {
                                Text(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    text = "Chặn nâng cao",
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF7A7A7A)
                                    )
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_question,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = "Chặn theo nhóm số",
                                    onClick = {
                                        viewModel.onEvent(BlockManageEvent.BlockByGroupClicked)
                                    }
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_safari,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = "Chặn một số bất kỳ",
                                    onClick = {
                                        viewModel.onEvent(BlockManageEvent.BlockByKeywordClicked)
                                    }
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_country,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = "Chặn theo mã quốc gia",
                                    onClick = {
                                        viewModel.onEvent(BlockManageEvent.BlockByCountryClicked)
                                    }
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_call,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = "Chặn theo số seri",
                                    onClick = {
                                        viewModel.onEvent(BlockManageEvent.BlockBySerialClicked)
                                    }
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_security,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = "Mức độ bảo vệ",
                                    onClick = {}
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_default_block,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = "Danh sách chặn",
                                    onClick = {
                                        viewModel.onEvent(BlockManageEvent.ManageBlockListClicked, navController)
                                    }
                                )
                            }
                        }
                    }
                    item(key = "spacer_2") { Spacer(modifier = Modifier.height(40.dp)) }
                }
            }
        }
    }
}

@Composable
fun SettingsRow(
    leftIconResId: Int,
    rightIconResId: Int,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = leftIconResId),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF131313)
                ),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Image(
            painter = painterResource(id = rightIconResId),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
    }
}