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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale

@Composable
fun BlockManageScreen(
    navController: NavController,
    viewModel: BlockManageViewModel
) {
    val state by viewModel.state.collectAsState()
    var selectedTabIndex by remember { mutableStateOf(0) }
    val backgroundImages = listOf(
        com.f19.designsystem.R.drawable.bg_blocked,
        com.f19.designsystem.R.drawable.bg_blocked,
        com.f19.designsystem.R.drawable.bg_blocked
    )

    LaunchedEffect(Unit) {
        viewModel.getBlockSetting()
    }

    LaunchedEffect(state.settingBlockResponse) {
        Log.d("BlockManageScreen", "blockNonContacts: ${state.settingBlockResponse?.data?.blockNonContacts}")
        Log.d("BlockManageScreen", "blockForeignNumbers: ${state.settingBlockResponse?.data?.blockForeignNumbers}")
        Log.d("BlockManageScreen", "blockUnknownNumbers: ${state.settingBlockResponse?.data?.blockUnknownNumbers}")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
    ) {
        // Phần Tab và Hình ảnh
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(DeviceUtils.statusBarHeight() + 217.dp)
        ) {
            // Hình ảnh chiếm toàn bộ Box, thay đổi theo tab
            Image(
                painter = painterResource(id = backgroundImages[selectedTabIndex]),
                contentDescription = "Background Image",
                modifier = Modifier
                    .fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            // Nút back đặt ở góc trên cùng bên trái, cách mép trên 20 dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, start = 8.dp) // Cách mép trên 20 dp và padding ngang 16 dp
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
            }

            // Tab bar với giao diện giống hình
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 33.dp, start = 16.dp, end = 16.dp)
                    .background(color = Color(0x61FFFFFF), shape = RoundedCornerShape(size = 100.dp))
                    .padding(start = 8.dp, top = 5.dp, end = 8.dp, bottom = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabTitles = listOf("Tối thiểu", "Cơ bản", "Tối đa")
                tabTitles.forEachIndexed { index, title ->
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = true) // Mỗi tab chiếm 1/3 của (chiều rộng - 32 dp)
                            .let {
                                if (selectedTabIndex == index) {
                                    it.shadow(
                                        elevation = 16.dp,
                                        spotColor = Color(0x66000000),
                                        ambientColor = Color(0x66000000)
                                    )
                                        .height(41.dp)
                                        .background(
                                            color = Color(0xFFFFFFFF),
                                            shape = RoundedCornerShape(size = 100.dp)
                                        )
                                        .padding(start = 15.dp, top = 10.dp, end = 15.dp, bottom = 10.dp) // Giảm padding
                                } else {
                                    it.height(41.dp)
                                        .padding(start = 8.dp, top = 5.dp, end = 8.dp, bottom = 5.dp) // Không có background
                                }
                            }
                            .clickable { selectedTabIndex = index }
                    ) {
                        Text(
                            text = title,
                            color = if (selectedTabIndex == index) Color.Black else Color.White, // Màu đen khi chọn
                            fontSize = 16.sp,
                            fontWeight = if (selectedTabIndex == index) FontWeight.W600 else FontWeight.W600,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 4.dp) // Padding ngang để đảm bảo text không bị cắt
                        )
                    }
                }
            }
        }
        // Nội dung chính (Chặn tự động và Chặn nâng cao)
        if (state.isLoading || state.settingBlockResponse == null) {
            LoadingOverlay(isLoading = true, title = "Đang tải...") {}
        } else {
            LoadingOverlay(isLoading = false, title = "Đang tải...") {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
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
            .padding(vertical = 16.dp),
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