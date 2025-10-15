package com.f19.filtered_call_list.ui.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.material.rememberBottomSheetState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.call.extensions.formatDayCode
import com.f19.call.model.CallLogItem
import com.f19.call.model.Events
import com.f19.call.model.RecentCall
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.constants.ViewProfile
import com.f19.designsystem.components.action_bar.ContextualActionBar
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.components.textfield.SearchMenuItem
import com.f19.diler_screen.ui.view.compose.DialPad
import com.f19.diler_screen.ui.view.compose.DialerContactCard
import com.f19.filtered_call_list.ui.viewmodel.FilteredCallListViewModel
import com.f19.model.ViewProfileArgs
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.view.component.ConfirmBlockDialog
import com.f19.phone.ui.view.component.call_log.CallLogItemCard
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilteredCallListScreen(
    page: String = "",
    onBackPressed: () -> Unit,
    navigateToViewProfile: (ViewProfileArgs) -> Unit,
    navigateToAddContact: (String) -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<FilteredCallListViewModel>()
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }

    val isAllSelected = remember(state.selectedItems, state.allLogs) {
        state.selectedItems.size == state.allLogs.filterIsInstance<RecentCall>().size
                && state.selectedItems.isNotEmpty()
    }

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteSelectedConfirmDialog by remember { mutableStateOf(false) }
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberBottomSheetState(BottomSheetValue.Collapsed)
    )
    val scope = rememberCoroutineScope()
    // Sử dụng state từ ViewModel thay vì local state
    var searchPhoneNumber = state.searchPhoneNumber

    val titleTopBar = when (state.page) {
        "outgoing" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_title_outgoing)
        "incoming" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_title_incoming)
        "missed" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_title_missed)
        "blocked" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_title_blocked)
        else -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_title_default)
    }

    LaunchedEffect(page) {
        viewModel.setUpPage(page)
    }

    // Theo dõi trạng thái của bottom sheet
    LaunchedEffect(scaffoldState.bottomSheetState.currentValue) {
        if (scaffoldState.bottomSheetState.currentValue == BottomSheetValue.Collapsed) {
            viewModel.clearSearchPhoneNumber()
        }
    }

    // EventBus để xử lý các event từ bên ngoài
    DisposableEffect(Unit) {
        val subscriber = object {
            @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
            fun onInitCallLogIfPermissionGranted(e: Events.InitCallLogIfPermissionGranted) {
                // Xử lý
                viewModel.initCallLogIfPermissionGranted()
                // Dọn sticky nếu muốn chỉ nhận 1 lần
                EventBus.getDefault()
                    .removeStickyEvent(Events.InitCallLogIfPermissionGranted::class.java)
            }

            @Subscribe(threadMode = ThreadMode.MAIN)
            fun onRefreshCallLog(e: Events.RefreshCallLog) {
                viewModel.refreshCallLogData()
            }
        }

        EventBus.getDefault().register(subscriber)
        onDispose {
            EventBus.getDefault().unregister(subscriber)
        }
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

    if (showDeleteSelectedConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteSelectedConfirmDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White,
            tonalElevation = 8.dp,
            title = {
                Text(
                    text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_deleteSelectedDialog_title),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF333333)
                    )
                )
            },
            text = {
                Text(
                    text = stringResource(
                        com.f19.l10n.R.string.filteredCallListScreen_deleteSelectedDialog_message,
                        state.selectedItems.size
                    ),
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xB2000000)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSelected()
                        showDeleteSelectedConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE23744),
                        containerColor = Color(0x33E23744)
                    ),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(stringResource(com.f19.l10n.R.string.filteredCallListScreen_deleteSelectedDialog_confirm))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteSelectedConfirmDialog = false },
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(1.dp, Color(0xB2333333)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xB2333333),
                        containerColor = Color(0xFFFFFFFF)
                    )
                ) {
                    Text(stringResource(com.f19.l10n.R.string.filteredCallListScreen_deleteSelectedDialog_cancel))
                }
            }
        )
    }

    LoadingOverlay(
        isLoading = state.isLoading,
        title = stringResource(com.f19.l10n.R.string.filteredCallListScreen_loading)
    ) {
        BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = 0.dp,
            backgroundColor = Color.Transparent,
            sheetContent = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
//                    .align(Alignment.BottomCenter)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.Top
                ) {
                    DialPad(
                        current = searchPhoneNumber,
                        onKeyPress = { digit ->
                            // Legacy callback - không sử dụng khi có onTextChange
                        },
                        onDelete = {
                            // Legacy callback - không sử dụng khi có onTextChange
                        },
                        onCall = {
                            viewModel.onDialPadCall()
                        },
                        onAddContact = {
                            navigateToAddContact(searchPhoneNumber)
                        },
                        onTextChange = { newText ->
                            viewModel.updateSearchPhoneNumber(newText)
                        }
                    )
                }
            }

        ) {

            Scaffold(
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = {
                            scope.launch {
                                scaffoldState.bottomSheetState.expand()
                            }
                        },
                        shape = CircleShape,
                        containerColor = Color(0xff24A85D),
                        modifier = Modifier.size(51.dp),
                        elevation = FloatingActionButtonDefaults.elevation()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_keyboard),
                            contentDescription = stringResource(com.f19.l10n.R.string.filteredCallListScreen_contentDescription_dialPad),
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
                                showDeleteSelectedConfirmDialog = true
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
                                onClick = onBackPressed,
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
                                    contentDescription = stringResource(com.f19.l10n.R.string.filteredCallListScreen_contentDescription_moreOptions),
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
                                        text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_menu_outgoingCalls)
                                    ) {
                                        viewModel.setUpPage("outgoing")
                                        menuExpanded = false
                                    }

                                    SearchMenuItem(
                                        icon = R.drawable.ic_incoming_call, // mũi tên xuống xanh
                                        text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_menu_incomingCalls)
                                    ) {
                                        viewModel.setUpPage("incoming")
                                        menuExpanded = false
                                    }

                                    SearchMenuItem(
                                        icon = R.drawable.ic_missed_call, // tick đỏ
                                        text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_menu_missedCalls)
                                    ) {
                                        viewModel.setUpPage("missed")
                                        menuExpanded = false
                                    }

                                    SearchMenuItem(
                                        icon = R.drawable.ic_number_has_been_blocked, // biển cấm
                                        text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_menu_blockedCalls)
                                    ) {
                                        viewModel.setUpPage("blocked")
                                        menuExpanded = false
                                    }

                                    SearchMenuItem(
                                        icon = R.drawable.ic_delete,  // thùng rác
                                        text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_menu_deleteAllCalls)
                                    ) {
                                        viewModel.deleteAllCalls()
                                        menuExpanded = false
                                    }

                                    // Chỉ hiển thị menu item "Đặt SIM mặc định" khi có ít nhất 2 SIM
                                    if (state.simAccounts.size >= 2) {
                                        SearchMenuItem(
                                            icon = com.f19.designsystem.R.drawable.ic_sim, // SIM
                                            text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_menu_setDefaultSim)
                                        ) {
                                            viewModel.showDefaultSimSelection()
                                            menuExpanded = false
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (state.searchPhoneNumber.isEmpty() || scaffoldState.bottomSheetState.currentValue != BottomSheetValue.Expanded) {
                        // Hiển thị empty state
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
                                                text = formatDayCode(item.timestamp, context),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(
                                                        vertical = 8.dp,
                                                        horizontal = 16.dp
                                                    ),
                                                style = TextStyle(
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.DarkGray
                                                )
                                            )
                                        }

                                        is RecentCall -> {
                                            val selected =
                                                state.selectedItems.any { it.id == item.id }
                                            val profileLoadingState =
                                                state.profileLoadingStates[item.phoneNumber]
                                                    ?: ProfileLoadingState.IDLE
                                            val isItemLoading =
                                                profileLoadingState == ProfileLoadingState.LOADING

                                            // Trigger profile loading khi item xuất hiện
                                            LaunchedEffect(item.phoneNumber) {
                                                viewModel.onCallLogItemVisible(item.phoneNumber)
                                            }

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
                                                        navigateToViewProfile(
                                                            ViewProfileArgs(
                                                                item.phoneNumber,
                                                                item.contactId.toString(),
                                                                false
                                                            )
                                                        )
                                                    }
                                                },
                                                isSelected = selected,
                                                selectionMode = state.selectionMode,
                                                isLoading = isItemLoading,
                                                onCall = {
                                                    viewModel.callHandle(item.phoneNumber)
                                                },
                                                simCount = state.simAccounts.size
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
                                            "outgoing" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_emptyState_noOutgoingCalls)
                                            "incoming" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_emptyState_noIncomingCalls)
                                            "missed" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_emptyState_noMissedCalls)
                                            "blocked" -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_emptyState_noBlockedCalls)
                                            else -> stringResource(com.f19.l10n.R.string.filteredCallListScreen_emptyState_noCalls)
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
                    } else if (scaffoldState.bottomSheetState.currentValue == BottomSheetValue.Expanded && state.searchPhoneNumber.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .clickable {
                                    scope.launch {
                                        scaffoldState.bottomSheetState.collapse()
                                        viewModel.clearSearchPhoneNumber()
                                    }
                                }) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(com.f19.l10n.R.string.filteredCallListScreen_section_contacts),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(600),
                                    color = Color(0xFF606060),

                                    )
                            )
                            Spacer(modifier = Modifier.height(17.dp))
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(17.dp),
                            ) {
                                items(state.matchingContacts, key = { it.id }) { log ->
                                    DialerContactCard(
                                        log,
                                        query = state.searchPhoneNumber,
                                        onCall = {
                                            viewModel.callHandle(log.phoneNumbers[0].value)
                                        },
                                        onSelect = {
                                            navigateToViewProfile(
                                                ViewProfileArgs(
                                                    log.phoneNumbers[0].value,
                                                    log.contactId.toString(),
                                                    false
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.showCallUiHandle) {
                CallUiHandle(
                    phoneNumber = state.phoneNumber,
                    onDismiss = { viewModel.onCallUiHandleDismiss() }
                )
            }
            if (state.showSetDefaultSim) {
                CallUiHandle(
                    phoneNumber = state.phoneNumber,
                    onDismiss = { viewModel.onSetDefaultSimDismiss() },
                    showSetDefaultSim = true
                )
            }
        }
    }
}