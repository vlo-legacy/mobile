package com.f19.phone.ui.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.call.extensions.formatDayCode
import com.f19.call.model.CallLogItem
import com.f19.call.model.Events
import com.f19.call.model.RecentCall
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.action_bar.ContextualActionBar
import com.f19.designsystem.components.textfield.AnimatedSearchField
import com.f19.designsystem.components.textfield.SearchMenuAction
import com.f19.diler_screen.ui.view.DialerScreen
import com.f19.model.ViewProfileArgs
import com.f19.phone.ui.state.ProfileLoadingState
import com.f19.phone.ui.state.Seg
import com.f19.phone.ui.view.component.ConfirmBlockDialog
import com.f19.phone.ui.view.component.UnBlockDialog
import com.f19.phone.ui.view.component.blocked_contacts.BlockContactCard
import com.f19.phone.ui.view.component.call_log.CallLogItemCard
import com.f19.phone.ui.view.component.favorite_contacts.FavoriteContacts
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import com.f19.resource.R
import fzPoppins
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneScreen(
    onBackPressed: () -> Unit,
    navigateToBlockScreen: () -> Unit,
    navigateToAddFavouriteScreen: () -> Unit,
    navigateToFilterCall: (String) -> Unit,
    navigateToSearch: () -> Unit,
    navigateToViewProfile: (ViewProfileArgs) -> Unit,
    navigateToDetailMessage: (Long, String, String) -> Unit,
    navigateToDialer: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    val context = LocalContext.current
    val viewModel = hiltViewModel<PhoneScreenViewModel>()
    val snackbarViewModel = hiltViewModel<AppSnackbarViewModel>()
    val layoutDirection = LocalLayoutDirection.current

    val state by viewModel.state.collectAsState()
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
                    text = stringResource(com.f19.l10n.R.string.phoneScreen_deleteAllCallsDialog_title),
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
                    text = stringResource(com.f19.l10n.R.string.phoneScreen_deleteAllCallsDialog_message),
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
                    Text(stringResource(com.f19.l10n.R.string.phoneScreen_dialog_delete))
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
                    Text(stringResource(com.f19.l10n.R.string.phoneScreen_dialog_cancel))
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
                    text = stringResource(com.f19.l10n.R.string.phoneScreen_deleteSelectedCallsDialog_title),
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
                        com.f19.l10n.R.string.phoneScreen_deleteSelectedCallsDialog_message,
                        selectedItems.size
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
                        viewModel.deleteSelectedCalls()
                        showDeleteSelectedConfirmDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFFE23744),
                        containerColor = Color(0x33E23744)
                    ),
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(stringResource(com.f19.l10n.R.string.phoneScreen_dialog_delete))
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
                    Text(stringResource(com.f19.l10n.R.string.phoneScreen_dialog_cancel))
                }
            }
        )
    }

    val blockSuccessMessage =
        stringResource(com.f19.l10n.R.string.phoneScreen_snackbar_blockSuccess)
    val unblockSuccessMessage =
        stringResource(com.f19.l10n.R.string.phoneScreen_snackbar_unblockSuccess)

    LaunchedEffect(state.blockSuccess) {
        if (state.blockSuccess) {
            state.blockSuccess.let { errMsg ->
                snackbarViewModel.showSuccess(
                    message = blockSuccessMessage,
                )
            }
        }
    }

    LaunchedEffect(state.unblockSuccess) {
        if (state.unblockSuccess) {
            state.unblockSuccess.let { errMsg ->
                snackbarViewModel.showSuccess(
                    message = unblockSuccessMessage,
                )
            }
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackPressed,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = "Back",
                        tint = Color(0xFF000000)
                    )
                }
                Text(
                    text = stringResource(id = com.f19.l10n.R.string.phoneScreen_title),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color(0xFF000000),
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        },
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        floatingActionButton = {
            when (state.selectedSegment) {
                Seg.ALL -> {
                    FloatingActionButton(
                        onClick = navigateToDialer,
                        shape = CircleShape,
                        containerColor = Color(0xff24A85D),
                        modifier = Modifier.size(51.dp),
                        elevation = FloatingActionButtonDefaults.elevation()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_keyboard),
                            contentDescription = stringResource(com.f19.l10n.R.string.phoneScreen_contentDescription_dialPad),
                            modifier = Modifier
                                .size(width = 26.dp, height = 22.dp)
                        )
                    }
                }

                Seg.BLOCKED -> {
                    FloatingActionButton(
                        onClick = navigateToBlockScreen,
                        shape = CircleShape,
                        containerColor = Color(0xff24A85D),
                        modifier = Modifier.size(51.dp),
                        elevation = FloatingActionButtonDefaults.elevation()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add2),
                            contentDescription = stringResource(com.f19.l10n.R.string.phoneScreen_contentDescription_addFavoriteContact),
                            modifier = Modifier
                                .size(22.dp),
                            tint = Color.White
                        )
                    }
                }

                Seg.FAVORITE -> {
                    FloatingActionButton(
                        onClick = {
                            navigateToAddFavouriteScreen
                        },
                        shape = CircleShape,
                        containerColor = Color(0xff24A85D),
                        modifier = Modifier.size(51.dp),
                        elevation = FloatingActionButtonDefaults.elevation()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add2),
                            contentDescription = stringResource(com.f19.l10n.R.string.phoneScreen_contentDescription_addFavoriteContact),
                            modifier = Modifier
                                .size(22.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.padding(
                start = padding.calculateStartPadding(layoutDirection),
                end = padding.calculateStartPadding(layoutDirection),
                top = padding.calculateTopPadding(),
            ), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            val onMenuAction: (SearchMenuAction) -> Unit = { action ->
                when (action) {
                    SearchMenuAction.Outgoing ->
                        navigateToFilterCall("outgoing")

                    SearchMenuAction.Incoming ->
                        navigateToFilterCall("incoming")

                    SearchMenuAction.Missed ->
                        navigateToFilterCall("missed")

                    SearchMenuAction.Blocked ->
                        navigateToFilterCall("blocked")

                    SearchMenuAction.DeleteAll ->
                        showDeleteAllConfirmDialog = true

                    SearchMenuAction.DefaultSim ->
                        viewModel.showSetDefaultSim()
                }
            }
            if (state.selectedSegment == Seg.ALL && selectionMode) {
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
                    onClick = navigateToSearch,
                    onMenuAction = onMenuAction,
                    isSearchAll = state.selectedSegment == Seg.ALL,
                    simCount = state.simCount
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth()
            ) {
                listOf(
                    Seg.ALL to Pair(
                        R.drawable.ic_all,
                        stringResource(com.f19.l10n.R.string.phoneScreen_segment_all)
                    ),
                    Seg.BLOCKED to Pair(
                        R.drawable.ic_number_has_been_blocked,
                        stringResource(com.f19.l10n.R.string.phoneScreen_segment_blocked)
                    ),
                    Seg.FAVORITE to Pair(
                        R.drawable.ic_tym,
                        stringResource(com.f19.l10n.R.string.phoneScreen_segment_favorite)
                    )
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
                            text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noCalls_title),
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
                            text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noCalls_subtitle),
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
                            text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noPermission_title),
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
                            text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noPermission_subtitle),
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
                                        text = formatDayCode(item.timestamp, context),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 16.dp),
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            fontFamily = fzPoppins,
                                            fontWeight = FontWeight(400),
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
                                        selectionMode = selectionMode,
                                        isLoading = isItemLoading,
                                        onCall = {
                                            viewModel.callHandle(item.phoneNumber)
                                        },
                                        simCount = state.simCount
                                    )
                                }

                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(90.dp))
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
            } else if (state.selectedSegment == Seg.BLOCKED) {
                if (state.blockContactsVlo.isEmpty()) {
                    Spacer(modifier = Modifier.height(60.dp))
                    Image(
                        painter = painterResource(id = R.drawable.empty_bloc_call_list),
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noBlocked_title),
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
                        text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noBlocked_subtitle),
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
                    LazyColumn {
                        items(state.blockContactsVlo, key = { it.primaryPhone }) { log ->
                            BlockContactCard(
                                blockedNumber = log,
                                actionClick = {
                                    navigateToViewProfile(
                                        ViewProfileArgs(
                                            log.primaryPhone,
                                            contactId = "",
                                            false
                                        )
                                    )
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
                        text = stringResource(com.f19.l10n.R.string.phoneScreen_emptyState_noFavorites_title),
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
                } else {
                    FavoriteContacts(
                        vm = viewModel,
                        navigateToDetailMessage = { threadId, contactAddress, contactName ->
                            navigateToDetailMessage(threadId, contactAddress, contactName)
                        },
                        navigateToViewProfile = { viewProfileArgs ->
                            navigateToViewProfile(viewProfileArgs)
                        }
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