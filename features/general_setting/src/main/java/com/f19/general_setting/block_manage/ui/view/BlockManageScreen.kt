package com.f19.general_setting.block_manage.ui.view

import android.util.Log
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.block_manage.ui.view.widget.CustomIOSSwitch
import com.f19.general_setting.block_manage.ui.viewmodel.BlockManageViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockManageScreen(
    navController: NavController,
    viewModel: BlockManageViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val context = LocalContext.current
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
        R.drawable.bg_block_off,
        R.drawable.bg_block_normal,
        R.drawable.bg_block_max
    )


    val  title = listOf(
        stringResource(com.f19.l10n.R.string.blockManage_protectionMinimal),
        stringResource(com.f19.l10n.R.string.blockManage_protectionBasic),
        stringResource(com.f19.l10n.R.string.blockManage_protectionMaximum)
    )
    val subTitle = listOf(
        stringResource(com.f19.l10n.R.string.blockManage_descriptionMinimal),
        stringResource(com.f19.l10n.R.string.blockManage_descriptionBasic),
        stringResource(com.f19.l10n.R.string.blockManage_descriptionMaximum)
    )

    LaunchedEffect(state.settingBlockResponse) {
        if (state.settingBlockResponse != null) {
            isUserInteraction = false
        }
    }

    val tabTitles = listOf(
        stringResource(com.f19.l10n.R.string.blockManage_tabOff),
        stringResource(com.f19.l10n.R.string.blockManage_tabBasic),
        stringResource(com.f19.l10n.R.string.blockManage_tabMaximum)
    )
    val config = LocalConfiguration.current

    // Hiển thị Snackbar cho lỗi
    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarViewModel.showError(context.getString(com.f19.l10n.R.string.blockManage_blockFailedMsg))
            viewModel.clearMessage()
        }
    }

    // Hiển thị Snackbar cho thành công
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            snackbarViewModel.showError(context.getString(com.f19.l10n.R.string.blockManage_blockSuccessMsg))
            viewModel.clearMessage()
        }
    }


    LoadingOverlay(isLoading = state.isLoading, title = stringResource(com.f19.l10n.R.string.blockManage_loading)) {
        MaxSizeColumn {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = backgroundImages[selectedTabIndex]),
                    contentDescription = "",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                )
                IconButton(
                    onClick = navController::navigateUp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, top = 32.dp)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .padding(start = 24.dp, top = 80.dp)
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(0.65f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = title[selectedTabIndex],
                            color = Color.White,
                            fontSize = 17.06.sp,
                            lineHeight = 27.78.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = subTitle[selectedTabIndex],
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Start
                        )
                    }
                    Spacer(modifier = Modifier.weight(0.4f))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 36.dp, end = 36.dp, bottom = 40.dp)
                        .align(Alignment.BottomCenter),
                ) {
                    TextSwitch(
                        selectedIndex = selectedTabIndex,
                        items = tabTitles,
                        onSelectionChange = {
                            selectedTabIndex = it
                            isUserInteraction = true
                        },
                    ) }

//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(start = 36.dp, end = 36.dp, bottom = 40.dp)
//                        .background(
//                            color = Color(0x61FFFFFF),
//                            shape = RoundedCornerShape(size = 100.dp)
//                        )
//                        .align(Alignment.BottomCenter),
//                    horizontalArrangement = Arrangement.SpaceEvenly,
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    tabTitles.forEachIndexed { index, title ->
//                        Box(
//                            modifier = Modifier
//                                .width(tabWidth)
//                                .padding(8.dp)
//                                .height(41.dp)
//                                .shadow(
//                                    elevation = if (selectedTabIndex == index) 16.dp else 0.dp,
//                                    spotColor = Color(0x66000000),
//                                    ambientColor = Color(0x66000000)
//                                )
//                                .background(
//                                    color = if (selectedTabIndex == index) Color.White else Color.Transparent,
//                                    shape = RoundedCornerShape(size = 100.dp)
//                                )
//                                .clip(shape = RoundedCornerShape(size = 100.dp))
//                                .clickable {
//                                    selectedTabIndex = index
//                                    isUserInteraction = true
//                                },
//                            contentAlignment = Alignment.Center
//                        ) {
//                            Text(
//                                text = title,
//                                color = if (selectedTabIndex == index) Color.Black else Color.White,
//                                style = TextStyle(
//                                    fontSize = 14.sp,
//                                    lineHeight = 19.sp,
//                                    fontFamily = fzPoppins,
//                                    fontWeight = FontWeight(600),
//                                    textAlign = TextAlign.Center,
//                                ),
//                                maxLines = 1,
//                                overflow = TextOverflow.Ellipsis
//                            )
//                        }
//                    }
//                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize()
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
                                maxLines = 1,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                text = stringResource(com.f19.l10n.R.string.blockManage_sectionAutoBlock),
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
                                    text = stringResource(com.f19.l10n.R.string.blockManage_blockNonContacts),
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
                                            false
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
                                    text = stringResource(com.f19.l10n.R.string.blockManage_blockForeignNumbers),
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
                                text = stringResource(com.f19.l10n.R.string.blockManage_sectionAdvancedBlock),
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
                                text = stringResource(com.f19.l10n.R.string.blockManage_blockByCountry),
                                onClick = {
                                    viewModel.onEvent(
                                        BlockManageEvent.BlockByCountryClicked,
                                        navController
                                    )
                                },
                            )
                            Divider(
                                color = Color(0xFFF5F5F5),
                                thickness = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SettingsRow(
                                leftIconResId = R.drawable.ic_call,
                                rightIconResId = R.drawable.ic_arrow_right,
                                text = stringResource(com.f19.l10n.R.string.blockManage_blockBySerial),
                                onClick = {
                                    viewModel.onEvent(
                                        BlockManageEvent.BlockBySerialClicked,
                                        navController
                                    )
                                },
                            )
                            Divider(
                                color = Color(0xFFF5F5F5),
                                thickness = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SettingsRow(
                                leftIconResId = R.drawable.ic_default_block,
                                rightIconResId = R.drawable.ic_arrow_right,
                                text = stringResource(com.f19.l10n.R.string.blockManage_manageBlockList),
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
        }
        Image(
            painter = painterResource(id = rightIconResId),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
    }
}

fun ContentDrawScope.drawWithLayer(block: ContentDrawScope.() -> Unit) {
    with(drawContext.canvas.nativeCanvas) {
        val checkPoint = saveLayer(null, null)
        block()
        restoreToCount(checkPoint)
    }
}

@Composable
private fun TextSwitch(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    items: List<String>,
    onSelectionChange: (Int) -> Unit
) {
    BoxWithConstraints(
        modifier
            .height(51.dp)
            .clip(RoundedCornerShape(size = 100.dp))
            .background(
                color = Color(0x61FFFFFF),
                shape = RoundedCornerShape(size = 100.dp)
            )
    ) {
        if (items.isNotEmpty()) {
            val maxWidth = this.maxWidth
            val tabWidth = maxWidth / items.size
            val padding = 8.dp

            val indicatorOffset by animateDpAsState(
                targetValue = (tabWidth * selectedIndex) + padding,
                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                label = "indicator offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth - (padding * 2))
                    .fillMaxHeight()
                    .padding(vertical = padding)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(100.dp)
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                items.forEachIndexed { index, text ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(padding)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember {
                                    MutableInteractionSource()
                                },
                                indication = null,
                                onClick = {
                                    onSelectionChange(index)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = text,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = if (index == selectedIndex) Color.Black else Color.White
                        )
                    }
                }
            }
        }
    }
}
