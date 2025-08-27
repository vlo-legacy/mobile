package com.f19.phone.ui.view

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
//import coil.ImageLoader
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import com.f19.phone.ui.state.ProfileLoadingState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.f19.call.extensions.formatDayCode
import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.Events
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.constants.Destination
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.action_bar.ContextualActionBar
import com.f19.designsystem.components.textfield.AnimatedSearchField
import com.f19.designsystem.components.textfield.SearchMenuAction
import com.f19.call_ui_handle.view.widget.SimSelectionDialog
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.ConfirmBlockDialog
import com.f19.phone.ui.view.component.UnBlockDialog
import com.f19.phone.ui.view.component.blocked_contacts.BlockContactCard
import com.f19.phone.ui.view.component.call_log.CallLogItemCard
import com.f19.phone.ui.view.component.favorite_contacts.FavoriteContacts
import com.f19.resource.R
import fzPoppins
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts


@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneScreen(
    navController: NavController,
    viewModel: PhoneScreenViewModel,
    snackbarViewModel: AppSnackbarViewModel,
    showKeyBoard: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var filterMenu by remember { mutableStateOf(false) }

    val selectedItems by viewModel.selectedItems.collectAsState()
    val selectionMode by viewModel.selectionMode.collectAsState()

    val isAllSelected = remember(selectedItems, state.allLogs) {
        selectedItems.size == state.allLogs.filterIsInstance<RecentCall>().size
                && selectedItems.isNotEmpty()
    }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showUnBlocDialog by remember { mutableStateOf(false) }
    var showDeleteAllConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteSelectedConfirmDialog by remember { mutableStateOf(false) }

    // Permission launcher để yêu cầu quyền
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val hasPhoneStatePermission = results[android.Manifest.permission.READ_PHONE_STATE] == true
        val hasPhoneNumbersPermission =
            results[android.Manifest.permission.READ_PHONE_NUMBERS] == true

        if (hasPhoneStatePermission && hasPhoneNumbersPermission) {
            // Chỉ gửi event, không gọi trực tiếp để tránh duplicate
            EventBus.getDefault().post(Events.InitCallLogIfPermissionGranted)
        }
    }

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
                viewModel.handleNewCallFromEventBus()
            }

            @Subscribe(threadMode = ThreadMode.MAIN)
            fun onRefreshBlockedContacts(e: Events.RefreshBlockedContacts) {
                viewModel.fetchBlockedContactsVlo()
            }

            @Subscribe(threadMode = ThreadMode.MAIN)
            fun onRefreshFavouriteContacts(e: Events.RefreshFavouriteContacts) {
                viewModel.initializeFavoriteContacts()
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

    if (showUnBlocDialog) {
        UnBlockDialog(
            title = state.selectBlockedNumber?.primaryPhone.toString(),
            onDismiss = { showUnBlocDialog = false },
            onConfirm = {
                viewModel.unblockPhone()
                showUnBlocDialog = false
            }
        )
    }

    if (showDeleteAllConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirmDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White,
            tonalElevation = 8.dp,
            title = {
                Text(
                    text = "Xóa tất cả cuộc gọi",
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
                    text = "Bạn có chắc chắn muốn xóa tất cả cuộc gọi?",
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
                        viewModel.deleteAllCalls()
                        showDeleteAllConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE23744),
                        containerColor = Color(0x33E23744)
                    ),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteAllConfirmDialog = false },
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(1.dp, Color(0xB2333333)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xB2333333),
                        containerColor = Color(0xFFFFFFFF)
                    )
                ) {
                    Text("Hủy")
                }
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
                    text = "Xóa cuộc gọi đã chọn",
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
                    text = "Bạn có chắc chắn muốn xóa ${selectedItems.size} cuộc gọi đã chọn?",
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
                        viewModel.deleteSelectedCalls()
                        showDeleteSelectedConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE23744),
                        containerColor = Color(0x33E23744)
                    ),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text("Xóa")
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
                    Text("Hủy")
                }
            }
        )
    }

    LaunchedEffect(state.blockSuccess) {
        if (state.blockSuccess) {
            state.blockSuccess.let { errMsg ->
                snackbarViewModel.showSuccess(
                    message = "Thêm số chặn thành công",
                )
            }
        }
    }

    LaunchedEffect(state.unblockSuccess) {
        if (state.unblockSuccess) {
            state.unblockSuccess.let { errMsg ->
                snackbarViewModel.showSuccess(
                    message = "Xóa số chặn thành công",
                )
            }
        }
    }

    Scaffold(
        floatingActionButton = {
            when (state.selectedSegment) {
                Seg.ALL -> {
                    FloatingActionButton(
                        onClick = {
                            showKeyBoard()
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

                Seg.BLOCKED -> {
                    FloatingActionButton(
                        onClick = {
                            // Truyền blockContactsVlo qua savedStateHandle
                            navController.currentBackStackEntry?.savedStateHandle?.set(
                                "blockContactsVlo",
                                state.blockContactsVlo
                            )
                            navController.navigate(Destination.BlockPhoneVlo.path)
                        },
                        shape = CircleShape,
                        containerColor = Color(0xff24A85D),
                        modifier = Modifier.size(51.dp),
                        elevation = FloatingActionButtonDefaults.elevation()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_add),
                            contentDescription = "Add Blocked Contact",
                            modifier = Modifier
                                .size(width = 48.dp, height = 48.dp)
                        )
                    }
                }

                Seg.FAVORITE -> {
                    FloatingActionButton(
                        onClick = {
                            navController.navigate(Destination.ContactToFavourite.path)
                        },
                        shape = CircleShape,
                        containerColor = Color(0xff24A85D),
                        modifier = Modifier.size(51.dp),
                        elevation = FloatingActionButtonDefaults.elevation()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_add),
                            contentDescription = "Add Favorite Contact",
                            modifier = Modifier
                                .size(width = 48.dp, height = 48.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(20.dp))
            val onMenuAction: (SearchMenuAction) -> Unit = { action ->
                when (action) {
                    SearchMenuAction.Outgoing ->
                        navController.navigate(Destination.FilteredCallList.withArgs("outgoing"))
                    SearchMenuAction.Incoming ->
                        navController.navigate(Destination.FilteredCallList.withArgs("incoming"))
                    SearchMenuAction.Missed ->
                        navController.navigate(Destination.FilteredCallList.withArgs("missed"))
                    SearchMenuAction.Blocked ->
                        navController.navigate(Destination.FilteredCallList.withArgs("blocked"))
                    SearchMenuAction.DeleteAll ->
                        showDeleteAllConfirmDialog = true
                    SearchMenuAction.DefaultSim ->
                        viewModel.showDefaultSimSelection()
                }
            }
            if (state.selectedSegment==Seg.ALL && selectionMode) {
                ContextualActionBar(
                        selectedCount = selectedItems.size,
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
                AnimatedSearchField(
                    searchQuery = state.searchQuery,
                    onClick = { navController.navigate(Destination.Search.path) },
                    onMenuAction = onMenuAction,
                    isSearchAll = state.selectedSegment==Seg.ALL
                )
            }
//            when (state.selectedSegment) {
//                Seg.ALL -> if (selectionMode) {
//                    ContextualActionBar(
//                        selectedCount = selectedItems.size,
//                        isSelectedAll = isAllSelected,
//                        onClose = {
//                            viewModel.clearSelection()
//                        },
//                        onPin = {},
//                        onReport = {},
//                        onBlock = {
//                            showConfirmDialog = true
//                        },
//                        onDelete = {},
//                        onSelectAll = { viewModel.selectAllOrClear() },
//                    )
//                } else {
//                    AnimatedSearchField(
//                        searchQuery = state.searchQuery,
//                        onClick = {
//                            navController.navigate(Destination.Search.path)
//                        },
//                        onMenuAction = { action ->
//                            when (action) {
//                                SearchMenuAction.Outgoing -> {
//                                    navController.navigate(
//                                        Destination.FilteredCallList.withArgs("outgoing")
//                                    )
//                                }
//
//                                SearchMenuAction.Incoming -> {
//                                    navController.navigate(
//                                        Destination.FilteredCallList.withArgs("incoming")
//                                    )
//                                }
//
//                                SearchMenuAction.Missed -> {
//                                    navController.navigate(
//                                        Destination.FilteredCallList.withArgs("missed")
//                                    )
//                                }
//
//                                SearchMenuAction.Blocked -> {
//                                    navController.navigate(
//                                        Destination.FilteredCallList.withArgs("blocked")
//                                    )
//                                }
//
//                                SearchMenuAction.DeleteAll -> {
//                                    // Xử lý xóa tất cả cuộc gọi
//                                    showDeleteAllConfirmDialog = true
//                                }
//
//                                SearchMenuAction.DefaultSim -> {
//                                    // Xử lý đặt SIM mặc định
//                                    viewModel.showDefaultSimSelection()
//                                }
//                            }
//                        },
//                        isSearchAll = state.selectedSegment == Seg.ALL
//                    )
//                }
//
//                Seg.BLOCKED -> AnimatedSearchField(
//                    searchQuery = state.searchQuery,
//                    onClick = {
//                        navController.navigate(Destination.Search.path)
//                    },
//                    onMenuAction = { action ->
//                        when (action) {
//                            SearchMenuAction.Outgoing -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("outgoing")
//                                )
//                            }
//
//                            SearchMenuAction.Incoming -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("incoming")
//                                )
//                            }
//
//                            SearchMenuAction.Missed -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("missed")
//                                )
//                            }
//
//                            SearchMenuAction.Blocked -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("blocked")
//                                )
//                            }
//
//                            SearchMenuAction.DeleteAll -> {
//                                // Xử lý xóa tất cả cuộc gọi
//                                showDeleteAllConfirmDialog = true
//                            }
//
//                            SearchMenuAction.DefaultSim -> {
//                                // Xử lý đặt SIM mặc định
//                                viewModel.showDefaultSimSelection()
//                            }
//                        }
//                    },
//                    isSearchAll = state.selectedSegment == Seg.ALL
//                )
//                Seg.FAVORITE -> AnimatedSearchField(
//                    searchQuery = state.searchQuery,
//                    onClick = {
//                        navController.navigate(Destination.Search.path)
//                    },
//                    onMenuAction = { action ->
//                        when (action) {
//                            SearchMenuAction.Outgoing -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("outgoing")
//                                )
//                            }
//
//                            SearchMenuAction.Incoming -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("incoming")
//                                )
//                            }
//
//                            SearchMenuAction.Missed -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("missed")
//                                )
//                            }
//
//                            SearchMenuAction.Blocked -> {
//                                navController.navigate(
//                                    Destination.FilteredCallList.withArgs("blocked")
//                                )
//                            }
//
//                            SearchMenuAction.DeleteAll -> {
//                                // Xử lý xóa tất cả cuộc gọi
//                                showDeleteAllConfirmDialog = true
//                            }
//
//                            SearchMenuAction.DefaultSim -> {
//                                // Xử lý đặt SIM mặc định
//                                viewModel.showDefaultSimSelection()
//                            }
//                        }
//                    },
//                    isSearchAll = state.selectedSegment == Seg.ALL
//                )
//            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                listOf(
                    Seg.ALL to Pair(R.drawable.ic_all, "Tất cả"),
                    Seg.BLOCKED to Pair(R.drawable.ic_number_has_been_blocked, "Đã chặn"),
                    Seg.FAVORITE to Pair(R.drawable.ic_tym, "Yêu thích")
                ).forEach { (seg, pair) ->
                    val (resId, label) = pair
                    val isSelected = seg == state.selectedSegment
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onSegmentChange(seg) },
                        leadingIcon = {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                colorFilter = ColorFilter.tint(
                                    if (isSelected) Color(0xffffffff) else Color(
                                        0xff24A85D
                                    )
                                ),
                            )
                        },
                        label = {
                            Text(
                                label,
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = if (isSelected) Color(0xffffffff) else Color(0xff24A85D),

                                    letterSpacing = 0.25.sp,
                                )
                            )
                        },
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color.Transparent else Color(0xFF24A85D)
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF24A85D),
                            disabledContainerColor = Color.Transparent,
                        )
                    )
                }
            }
            if (state.selectedSegment == Seg.ALL) {
                if (state.recentCalls.isEmpty()) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Image(
                        painter = painterResource(id = R.drawable.empty_log_call_list),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    if (viewModel.hasPhonePermissions()) {
                        Text(
                            text = "Bạn chưa thực hiện cuộc gọi nào",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            style = TextStyle(
                                fontSize = 18.75.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color(0xFF4A4A4A),
                                textAlign = TextAlign.Center,
                            )
                        )
                        Text(
                            text = "Để gọi cho ai đó hãy nhấn vào danh bạ",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF9E9E9E),
                                textAlign = TextAlign.Center,
                            )
                        )
                    } else {
                        Text(
                            text = "Không vào được lịch sử cuộc gọi",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            style = TextStyle(
                                fontSize = 18.75.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color(0xFF4A4A4A),
                                textAlign = TextAlign.Center,
                            )
                        )
                        Text(
                            text = "Yêu cầu quyền truy cập",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .clickable {
                                    // Yêu cầu quyền READ_PHONE_STATE và READ_PHONE_NUMBERS
                                    val permissions = arrayOf(
                                        android.Manifest.permission.READ_PHONE_STATE,
                                        android.Manifest.permission.READ_PHONE_NUMBERS
                                    )
                                    permissionLauncher.launch(permissions)
                                },
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF0066CC), // Màu xanh để thể hiện có thể click
                                textAlign = TextAlign.Center,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                            )
                        )
                    }
                } else {
                    LazyColumn(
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
                                    val selected = selectedItems.any { it.id == item.id }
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
                                            if (!selectionMode) {
//                                                selectionMode = true
                                                viewModel.toggleSelect(item)
                                            }
                                        },
                                        onSelect = {
                                            if (selectionMode) viewModel.toggleSelect(
                                                item
                                            )
                                            else {
                                                navController.navigate(
                                                    Destination.ViewProfile.withArgs(
                                                        item.phoneNumber,
                                                        "false"
                                                    )
                                                )
                                            }
                                        },
                                        isSelected = selected,
                                        selectionMode = selectionMode,
                                        isLoading = isItemLoading,
                                        onCall = {
                                            viewModel.callHandle(item.phoneNumber)
                                        }
                                    )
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
            } else if (state.selectedSegment == Seg.BLOCKED) {
                if (state.blockContactsVlo.isEmpty()) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Image(
                        painter = painterResource(id = R.drawable.empty_bloc_call_list),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = "Bạn chưa chặn số điện thoại nào",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 18.75.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF4A4A4A),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Text(
                        text = "Bắt đầu trải nghiệm chặn ai đó trên VLO",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF9E9E9E),
                            textAlign = TextAlign.Center,
                        )
                    )
                } else {
                    LazyColumn(
                    ) {
                        items(state.blockContactsVlo, key = { it.primaryPhone!! }) { log ->
                            BlockContactCard(
                                blockedNumber = log,
                                actionClick = {
                                    showUnBlocDialog = true
                                    viewModel.selectBlock(log)
                                }
                            )
                        }
                    }
                }
            } else if (state.selectedSegment == Seg.FAVORITE) {
                if (state.favoriteCalls.isEmpty()) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Image(
                        painter = painterResource(id = R.drawable.empty_call_list_favorite),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = "Thêm vào các liên hệ yêu thích của bạn",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        style = TextStyle(
                            fontSize = 18.75.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFF4A4A4A),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Image(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Thêm vào yêu thích",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF374151),

                            textAlign = TextAlign.Center,
                        )
                    )
                    Spacer(modifier = Modifier.height(54.dp))
                } else {
                    FavoriteContacts(
                        vm = viewModel,
                        navController = navController
                    )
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
}