package com.f19.general_setting.block_manage.ui.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.block_manage.ui.view.widget.CustomIOSSwitch
import com.f19.general_setting.block_manage.ui.viewmodel.BlockManageViewModel
import com.f19.resource.R
import fzPoppins

@Composable
fun BlockManageScreen(
    navController: NavController,
    viewModel: BlockManageViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val state by viewModel.state.collectAsState()
    var selectedTabIndex by remember { mutableStateOf(0) }

    LaunchedEffect(state.settingBlockResponse?.protectionLevel) {
        val protectionLevel = state.settingBlockResponse?.protectionLevel
        if (protectionLevel != "CUSTOM") {
            selectedTabIndex = when (protectionLevel) {
                "OFF" -> 0
                "BASIC" -> 1
                "MAXIMUM" -> 2
                else -> 0
            }
        }
    }

    // Cập nhật protection level khi tab thay đổi
    var isUserInteraction by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTabIndex) {
        if (isUserInteraction) {
            val protectionLevel = when (selectedTabIndex) {
                0 -> "OFF"
                1 -> "BASIC"
                2 -> "MAXIMUM"
                else -> "OFF"
            }
            viewModel.onEvent(BlockManageEvent.ProtectionLevelChanged(protectionLevel))
        }
    }

    // Cập nhật selectedTabIndex khi protection level là CUSTOM
    LaunchedEffect(state.settingBlockResponse?.protectionLevel) {
        val protectionLevel = state.settingBlockResponse?.protectionLevel
        if (protectionLevel == "CUSTOM") {
            // Khi protection level là CUSTOM, không thay đổi selectedTabIndex
            // nhưng có thể hiển thị một indicator nào đó
        }
    }

    // Hàm helper để xác định giá trị switch theo API response
    fun getSwitchValueForProtectionLevel(switchType: String): Boolean {
        return when (switchType) {
            "blockNonContacts" -> state.settingBlockResponse?.blockNonContacts ?: false
            "blockUnknownNumbers" -> state.settingBlockResponse?.blockUnknownNumbers ?: false
            "blockForeignNumbers" -> state.settingBlockResponse?.blockForeignNumbers ?: false
            else -> false
        }
    }

    val backgroundImages = listOf(
        com.f19.designsystem.R.drawable.bg_no_blocked,
        com.f19.designsystem.R.drawable.bg_none_blocked,
        com.f19.designsystem.R.drawable.bg_full_blocked
    )

//    LaunchedEffect(Unit) {
//        viewModel.getBlockSetting()
//    }

    LaunchedEffect(state.settingBlockResponse) {
        Log.d(
            "BlockManageScreen",
            "blockNonContacts: ${state.settingBlockResponse?.blockNonContacts}"
        )
        Log.d(
            "BlockManageScreen",
            "blockForeignNumbers: ${state.settingBlockResponse?.blockForeignNumbers}"
        )
        Log.d(
            "BlockManageScreen",
            "blockUnknownNumbers: ${state.settingBlockResponse?.blockUnknownNumbers}"
        )

        // Reset user interaction flag sau khi API call thành công
        if (state.settingBlockResponse != null) {
            isUserInteraction = false
        }
    }

    val tabTitles = listOf(
        stringResource(com.f19.l10n.R.string.blockManageScreen_tab_off),
        stringResource(com.f19.l10n.R.string.blockManageScreen_tab_basic),
        stringResource(com.f19.l10n.R.string.blockManageScreen_tab_maximum)
    )
    val config = LocalConfiguration.current
    val tabWidth = remember(config.screenWidthDp) {
        (config.screenWidthDp.dp - 36.dp * 2) / tabTitles.size
    }

    // Hiển thị Snackbar cho lỗi
    LaunchedEffect(state.error) {
        state.error?.let { message ->
            snackbarViewModel.showError(message)
            viewModel.clearMessage()
        }
    }

    // Hiển thị Snackbar cho thành công
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            snackbarViewModel.showSuccess(message)
            viewModel.clearMessage()
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = stringResource(com.f19.l10n.R.string.blockManageScreen_loading)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Hình ảnh chiếm toàn bộ Box, thay đổi theo tab
            Image(
                painter = painterResource(id = backgroundImages[selectedTabIndex]),
                contentDescription = stringResource(com.f19.l10n.R.string.blockManageScreen_contentDescription_backgroundImage),
                modifier = Modifier
                    .fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            // Nút back đặt ở góc trên cùng bên trái, cách mép trên 20 dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = 8.dp
                    ) // Cách mép trên 20 dp và padding ngang 16 dp
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { navController.navigateUp() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.arrow_back),
                        contentDescription = stringResource(com.f19.l10n.R.string.blockManageScreen_contentDescription_back),
                        modifier = Modifier.size(16.dp),
                        colorFilter = ColorFilter.tint(Color.White),
                    )
                }
            }
//
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            ) {
                Spacer(modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.size(135.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(51.dp)
                        .padding(start = 36.dp, end = 36.dp)
                        .background(
                            color = Color(0x61FFFFFF),
                            shape = RoundedCornerShape(size = 100.dp)
                        ),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    tabTitles.forEachIndexed { index, title ->
                        Box(
                            modifier = Modifier
                                .width(tabWidth)
                                .padding(start = 8.dp, end = 8.dp)
                                .height(41.dp)
                                .shadow(
                                    elevation = if (selectedTabIndex == index) 16.dp else 0.dp,
                                    spotColor = Color(0x66000000),
                                    ambientColor = Color(0x66000000)
                                )
                                .background(
                                    color = if (selectedTabIndex == index) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(size = 100.dp)
                                )
                                .clickable {
                                    selectedTabIndex = index
                                    isUserInteraction = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (selectedTabIndex == index) Color.Black else Color.White,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(600),
                                    textAlign = TextAlign.Center,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.size(36.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
//                    item(key = "header") {
//                        Spacer(modifier = Modifier.size(28.dp))
//                        Box(
//                            modifier = Modifier
//                                .padding(start = 20.dp, end = 20.dp)
//                                .background(
//                                    color = Color(0xFFFFF0F0),
//                                    shape = RoundedCornerShape(size = 8.dp)
//                                )
//                                .fillMaxWidth()
//                                .height(33.dp)
//                                .clickable {
//                                    viewModel.onEvent(BlockManageEvent.UpdateSpamList)
//                                },
//                            contentAlignment = Alignment.Center
//                        ) {
//                            Row(
//                                verticalAlignment = Alignment.CenterVertically,
//                                horizontalArrangement = Arrangement.Center,
//                                modifier = Modifier.padding(horizontal = 15.dp)
//                            ) {
//                                Image(
//                                    painter = painterResource(id = R.drawable.ic_update_spam),
//                                    contentDescription = null,
//                                )
//                                Spacer(modifier = Modifier.size(12.dp))
//                                Text(
//                                    text = "Cập nhật danh sách spam",
//                                    style = TextStyle(
//                                        fontSize = 12.sp,
//                                        lineHeight = 18.sp,
//                                        fontFamily = fzPoppins,
//                                        fontWeight = FontWeight(400),
//                                        color = Color(0xFF7A7A7A),
//
//                                        )
//                                )
//                                Spacer(modifier = Modifier.weight(1f))
//                                Text(
//                                    text = "Cập nhật",
//                                    style = TextStyle(
//                                        fontSize = 12.sp,
//                                        lineHeight = 18.sp,
//                                        fontFamily = fzPoppins,
//                                        fontWeight = FontWeight(500),
//                                        color = Color(0xFFE23744),
//                                    )
//                                )
//                            }
//                        }
//                        Spacer(modifier = Modifier.size(18.dp))
//                    }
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
                                    maxLines = 1,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    text = stringResource(com.f19.l10n.R.string.blockManageScreen_section_autoBlock),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        lineHeight = 36.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF7A7A7A),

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
                                        text = stringResource(com.f19.l10n.R.string.blockManageScreen_setting_notInContacts),
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            lineHeight = 24.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF131313),

                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    CustomIOSSwitch(
                                        checked = state.settingBlockResponse?.blockNonContacts == true,
                                        onCheckedChange = { enabled ->
                                            isUserInteraction =
                                                false // Tắt flag để tránh gọi API từ LaunchedEffect
                                            viewModel.onEvent(
                                                BlockManageEvent.BlockNonContactsClicked(
                                                    enabled
                                                )
                                            )
                                        }
                                    )
                                }
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
//                                Row(
//                                    modifier = Modifier
//                                        .fillMaxWidth()
//                                        .padding(vertical = 16.dp),
//                                    horizontalArrangement = Arrangement.SpaceBetween,
//                                    verticalAlignment = Alignment.CenterVertically
//                                ) {
//                                    Text(
//                                        text = "Chặn số lạ",
//                                        style = TextStyle(
//                                            fontSize = 16.sp,
//                                            lineHeight = 24.sp,
//                                            fontFamily = fzPoppins,
//                                            fontWeight = FontWeight(400),
//                                            color = Color(0xFF131313),
//
//                                            textAlign = TextAlign.Center,
//                                        )
//                                    )
//                                    CustomIOSSwitch(
//                                        checked = state.settingBlockResponse?.blockUnknownNumbers == true,
//                                        onCheckedChange = { enabled ->
//                                            isUserInteraction =
//                                                false // Tắt flag để tránh gọi API từ LaunchedEffect
//                                            viewModel.onEvent(
//                                                BlockManageEvent.BlockUnknownNumbersClicked(
//                                                    enabled
//                                                )
//                                            )
//                                        }
//                                    )
//                                }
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
                                        text = stringResource(com.f19.l10n.R.string.blockManageScreen_setting_foreignNumbers),
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            lineHeight = 24.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF131313),

                                            textAlign = TextAlign.Center,
                                        )
                                    )
                                    CustomIOSSwitch(
                                        checked = state.settingBlockResponse?.blockForeignNumbers == true,
                                        onCheckedChange = { enabled ->
                                            isUserInteraction =
                                                false // Tắt flag để tránh gọi API từ LaunchedEffect
                                            viewModel.onEvent(
                                                BlockManageEvent.BlockForeignNumbersClicked(
                                                    enabled
                                                )
                                            )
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
                                    text = stringResource(com.f19.l10n.R.string.blockManageScreen_section_advancedBlock),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        lineHeight = 36.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFF7A7A7A),

                                        )
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_country,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = stringResource(com.f19.l10n.R.string.blockManageScreen_setting_blockByCountry),
                                    onClick = {
                                        viewModel.onEvent(
                                            BlockManageEvent.BlockByCountryClicked,
                                            navController
                                        )
                                    },
                                    itemCount = state.numberOfSerialBlock
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_call,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = stringResource(com.f19.l10n.R.string.blockManageScreen_setting_blockBySerial),
                                    onClick = {
                                        viewModel.onEvent(
                                            BlockManageEvent.BlockBySerialClicked,
                                            navController
                                        )
                                    },
                                    itemCount = state.numberOfCountryBlock
                                )
                                Divider(
                                    color = Color(0xFFF5F5F5),
                                    thickness = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                SettingsRow(
                                    leftIconResId = R.drawable.ic_default_block,
                                    rightIconResId = R.drawable.ic_arrow_right,
                                    text = stringResource(com.f19.l10n.R.string.blockManageScreen_setting_blockList),
                                    onClick = {
                                        viewModel.onEvent(
                                            BlockManageEvent.ManageBlockListClicked,
                                            navController
                                        )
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
    modifier: Modifier = Modifier,
    itemCount: Int = 0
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
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF131313),

                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.padding(start = 8.dp)
            )
//            if (itemCount > 0) {
//                Spacer(modifier = Modifier.width(8.dp))
//                Box(
//                    modifier = Modifier
//                        .size(20.dp)
//                        .background(
//                            color = Color(0x0D000000),
//                            shape = CircleShape
//                        ),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = itemCount.toString(),
//                        style = TextStyle(
//                            fontSize = 16.sp,
//                            fontFamily = fzPoppins,
//                            fontWeight = FontWeight.Medium,
//                            color = Color(0xFF15603E)
//                        )
//                    )
//                }
//            }
        }
        Image(
            painter = painterResource(id = rightIconResId),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
    }
}