package com.f19.general_setting.block_manage.ui.view

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.extensions.noRippleClickable
import com.f19.general_setting.advanced_blocking.ui.state.Page
import com.f19.general_setting.block_manage.ui.event.BlockManageEvent
import com.f19.general_setting.block_manage.ui.view.widget.CustomIOSSwitch
import com.f19.general_setting.block_manage.ui.viewmodel.BlockManageViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockManageScreen(
    onBackPress: () -> Unit,
    navigateBlockCountry: (String) -> Unit,
    navigateBlockSerial: (String) -> Unit,
    navigateBlockList: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<BlockManageViewModel>()
    val snackbarViewModel = hiltViewModel<AppSnackbarViewModel>()
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    var autoBlockLevel by remember { mutableStateOf(0) }

    LaunchedEffect(state.settingBlockResponse?.protectionLevel) {
        val protectionLevel = state.settingBlockResponse?.protectionLevel
        if (protectionLevel != "CUSTOM") {
            autoBlockLevel = when (protectionLevel) {
                "OFF" -> 0
                "BASIC" -> 1
                "MAXIMUM" -> 2
                else -> 0
            }
        }
    }

    LaunchedEffect(state.settingBlockResponse?.protectionLevel) {
        val protectionLevel = state.settingBlockResponse?.protectionLevel
        if (protectionLevel == "CUSTOM") {
            // Khi protection level là CUSTOM, không thay đổi selectedTabIndex
            // nhưng có thể hiển thị một indicator nào đó
        }
    }

    fun getSwitchValueForProtectionLevel(switchType: String): Boolean {
        return when (switchType) {
            "blockNonContacts" -> state.settingBlockResponse?.blockNonContacts ?: false
            "blockUnknownNumbers" -> state.settingBlockResponse?.blockUnknownNumbers ?: false
            "blockForeignNumbers" -> state.settingBlockResponse?.blockForeignNumbers ?: false
            else -> false
        }
    }

    val config = LocalConfiguration.current

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarViewModel.showError(context.getString(com.f19.l10n.R.string.blockManage_blockFailedMsg))
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            snackbarViewModel.showError(context.getString(com.f19.l10n.R.string.blockManage_blockSuccessMsg))
            viewModel.clearMessage()
        }
    }


    LoadingOverlay(
        isLoading = state.isLoading,
        title = stringResource(com.f19.l10n.R.string.blockManage_loading)
    ) {
        MaxSizeColumn(
            modifier = Modifier
                .background(Color(0xFFf2f3f5))
                .statusBarsPadding()
        ) {
            IconButton(
                onClick = onBackPress,
                modifier = Modifier
                    .size(40.dp)
                    .padding(start = 20.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "",
                    tint = Color(0xFF000000)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Chặn nâng cao",
                fontSize = 28.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                item(key = "spacer_after_title") {
                    Spacer(modifier = Modifier.height(20.dp))
                }

                item(key = "auto_block_card") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Chặn tự động",
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    color = Color.Black
                                )

                                CustomIOSSwitch(
                                    checked = autoBlockLevel > 0,
                                    onCheckedChange = {
                                        if (autoBlockLevel == 0) {
                                            viewModel.onEvent(
                                                BlockManageEvent.ProtectionLevelChanged(
                                                    "BASIC"
                                                )
                                            )
                                        } else {
                                            viewModel.onEvent(
                                                BlockManageEvent.ProtectionLevelChanged(
                                                    "OFF"
                                                )
                                            )
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(
                                            color = Color(0xFFD4F1E8),
                                            shape = RoundedCornerShape(16.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_auto_block),
                                            contentDescription = null,
                                            tint = Color(0xFF24A85D)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Chặn tự động",
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.Black
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Tự động chặn cuộc gọi từ các số điện thoại lừa đảo, quảng cáo, làm phiền...",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp,
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            AnimatedVisibility(
                                visible = autoBlockLevel > 0,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    Divider(
                                        color = Color(0xFFF0F0F0),
                                        thickness = 1.dp
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .noRippleClickable {
                                                viewModel.onEvent(
                                                    BlockManageEvent.ProtectionLevelChanged(
                                                        "BASIC"
                                                    )
                                                )
                                            }
                                            .padding(vertical = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Chặn cơ bản",
                                            fontSize = 16.sp,
                                            color = Color.Black
                                        )

                                        if (autoBlockLevel == 1) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color(0xFF34A676),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Divider(
                                        color = Color(0xFFF0F0F0),
                                        thickness = 1.dp
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .noRippleClickable {
                                                viewModel.onEvent(
                                                    BlockManageEvent.ProtectionLevelChanged(
                                                        "MAXIMUM"
                                                    )
                                                )
                                            }
                                            .padding(vertical = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Chặn nâng cao",
                                            fontSize = 16.sp,
                                            lineHeight = 24.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
                                            color = Color(0xFF131313),
                                        )

                                        if (autoBlockLevel == 2) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = Color(0xFF34A676),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "spacer_after_card") {
                    Spacer(modifier = Modifier.height(20.dp))
                }

                item(key = "auto_block_section") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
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
                                Log.d("TEST","state.settingBlockResponse.blockNonContacts: ${state.settingBlockResponse.blockNonContacts}")

                                CustomIOSSwitch(
                                    checked = state.settingBlockResponse.blockNonContacts,
                                    onCheckedChange = {
                                        viewModel.onEvent(
                                            BlockManageEvent.BlockNonContactsClicked(!state.settingBlockResponse.blockNonContacts)
                                        )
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
                                    .padding(vertical = 18.dp),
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
                                    checked = state.settingBlockResponse.blockForeignNumbers,
                                    onCheckedChange = {
                                        viewModel.onEvent(
                                            BlockManageEvent.BlockForeignNumbersClicked(!state.settingBlockResponse.blockForeignNumbers)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                item(key = "spacer_1") {
                    Spacer(modifier = Modifier.height(17.dp))
                }

                item(key = "advanced_block_section") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 2.dp)
                        ) {
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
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
                                    navigateBlockCountry(Page.BLOCK_BY_COUNTRY.value)
                                },
                            )
                            Divider(
                                color = Color(0xFFF5F5F5),
                                thickness = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SettingsRow(
                                leftIconResId = R.drawable.ic_block_serial_call,
                                rightIconResId = R.drawable.ic_arrow_right,
                                text = stringResource(com.f19.l10n.R.string.blockManage_blockBySerial),
                                onClick = {
                                    navigateBlockSerial(Page.BLOCK_BY_SERIAL.value)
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
                                onClick = navigateBlockList
                            )
                        }
                    }
                }
                item(key = "bottom_padding") {
                    Spacer(modifier = Modifier.height(40.dp))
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
            .noRippleClickable { onClick() }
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
