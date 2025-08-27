package com.f19.filtered_call_list.ui.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.TextFieldDefaults
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.TextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.call.extensions.formatDayCode
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.action_bar.ContextualActionBar
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.components.textfield.SearchMenuAction
import com.f19.designsystem.components.textfield.SearchMenuItem
import com.f19.filtered_call_list.ui.viewmodel.FilteredCallListViewModel
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.view.component.ConfirmBlockDialog
import com.f19.phone.ui.view.component.call_log.CallLogItemCard
import com.f19.report_phone.ui.event.ReportPhoneEvent
import com.f19.report_phone.ui.viewmodel.ReportPhoneViewModel
import com.f19.resource.R
import fzPoppins

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilteredCallListScreen(
    navController: NavController,
    page: String = "",
    viewModel: FilteredCallListViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    val state by viewModel.state.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val isAllSelected = remember(state.selectedItems, state.allLogs) {
        state.selectedItems.size == state.allLogs.filterIsInstance<RecentCall>().size
                && state.selectedItems.isNotEmpty()
    }

    var showConfirmDialog by remember { mutableStateOf(false) }

    val titleTopBar = when (state.page) {
        "outgoing" -> "Cuộc gọi đi"
        "incoming" -> "Cuộc gọi đến"
        "missed" -> "Cuộc gọi bị nhỡ"
        "blocked" -> "Cuộc gọi bị chặn"
        else -> "Lịch sử cuộc gọi"
    }

    LaunchedEffect(page) {
        viewModel.setUpPage(page)
    }

    if (showConfirmDialog) {
        ConfirmBlockDialog(
            onDismiss = { showConfirmDialog = false },
            onConfirm = {
                viewModel.blockSelected()
                showConfirmDialog = false
            }
        )
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {

                    },
                    shape = CircleShape,
                    containerColor = Color(0xff24A85D),
                    modifier = Modifier.size(51.dp),
                    elevation = FloatingActionButtonDefaults.elevation()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_keyboard),
                        contentDescription = "Dial Pad",
                        modifier = Modifier
                            .size(width = 26.dp, height = 22.dp)
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.selectionMode) {
                    ContextualActionBar(
                        selectedCount = state.selectedItems.size,
                        isSelectedAll = isAllSelected,
                        onClose = {
                            viewModel.clearSelection()
                        },
                        onPin = {},
                        onReport = {},
                        onBlock = {
                            showConfirmDialog = true
                        },
                        onDelete = {
                            viewModel.deleteSelected()
                        },
                        onSelectAll = { viewModel.selectAllOrClear() },
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .height(42.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                navController.navigateUp()
                            },
                            modifier = Modifier.size(12.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(12.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            modifier = Modifier.weight(1f),
                            text = titleTopBar,
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),

                                letterSpacing = 0.25.sp,
                            )
                        )
                        Box {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_pagination),
                                contentDescription = "More options",
                                tint = Color.Black,
                                modifier = Modifier
                                    .clickable { menuExpanded = true }
                            )
                            DropdownMenu(
                                containerColor = Color.White,
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                // đẩy nhẹ xuống cho đúng vị trí
                                offset = DpOffset(x = 0.dp, y = 8.dp)
                            ) {
                                SearchMenuItem(
                                    icon = R.drawable.ic_outgoing_call, // mũi tên lên xanh
                                    text = "Cuộc gọi đi"
                                ) {
                                    viewModel.setUpPage("outgoing")
                                    menuExpanded = false
                                }

                                SearchMenuItem(
                                    icon = R.drawable.ic_incoming_call, // mũi tên xuống xanh
                                    text = "Cuộc gọi đến"
                                ) {
                                    viewModel.setUpPage("incoming")
                                    menuExpanded = false
                                }

                                SearchMenuItem(
                                    icon = R.drawable.ic_missed_call, // tick đỏ
                                    text = "Cuộc gọi nhỡ"
                                ) {
                                    viewModel.setUpPage("missed")
                                    menuExpanded = false
                                }

                                SearchMenuItem(
                                    icon = R.drawable.ic_number_has_been_blocked, // biển cấm
                                    text = "Cuộc gọi bị chặn"
                                ) {
                                    viewModel.setUpPage("blocked")
                                    menuExpanded = false
                                }

                                SearchMenuItem(
                                    icon = R.drawable.ic_delete,  // thùng rác
                                    text = "Xóa tất cả cuộc gọi"
                                ) {
                                    viewModel.deleteAllCalls()
                                    menuExpanded = false
                                }

                                SearchMenuItem(
                                    icon = com.f19.designsystem.R.drawable.ic_sim, // SIM
                                    text = "Đặt SIM mặc định"
                                ) { }
                            }
                        }
                    }
                }

                // Hiển thị danh sách cuộc gọi được lọc
                if (state.allLogs.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(state.allLogs) { item ->
                            when (item) {
                                is CallLogItem.Date -> {
                                    Text(
                                        text = formatDayCode(item.timestamp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 16.dp),
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.DarkGray
                                        )
                                    )
                                }

                                is RecentCall -> {
                                    val selected = state.selectedItems.any { it.id == item.id }
                                    val profileLoadingState =
                                        state.profileLoadingStates[item.phoneNumber]
                                            ?: ProfileLoadingState.IDLE
                                    val isItemLoading =
                                        profileLoadingState == ProfileLoadingState.LOADING

                                    CallLogItemCard(
                                        item,
                                        actionLongClick = {
                                            if (!state.selectionMode) {
                                                viewModel.toggleSelect(item)
                                            }
                                        },
                                        onSelect = {
                                            if (state.selectionMode) {
                                                viewModel.toggleSelect(item)
                                            } else {
                                                navController.navigate(
                                                    Destination.ViewProfile.withArgs(
                                                        item.phoneNumber,
                                                        "false"
                                                    )
                                                )
                                            }
                                        },
                                        isSelected = selected,
                                        selectionMode = state.selectionMode,
                                        isLoading = isItemLoading,
                                        onCall = {
                                            viewModel.callHandle(item.phoneNumber)
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Hiển thị empty state
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.empty_log_call_list),
                                contentDescription = null,
                                modifier = Modifier.size(120.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = when (state.page) {
                                    "outgoing" -> "Không có cuộc gọi đi nào"
                                    "incoming" -> "Không có cuộc gọi đến nào"
                                    "missed" -> "Không có cuộc gọi nhỡ nào"
                                    "blocked" -> "Không có cuộc gọi bị chặn nào"
                                    else -> "Không có cuộc gọi nào"
                                },
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(500),
                                    color = Color(0xFF666666),
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
                if (state.showCallUiHandle) {
                    CallUiHandle(
                        phoneNumber = state.phoneNumber,
                        onDismiss = { viewModel.onCallUiHandleDismiss() }
                    )
                }
            }
        }
    }
} 