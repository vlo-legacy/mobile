package com.f19.message.presentation.conversationList

import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.extensions.safeCollectFlow
import com.f19.common.utils.SmsUtils.hasReadSmsPermission
import com.f19.common.utils.SmsUtils.isDefaultSmsApp
import com.f19.common.utils.formatMessageTime
import com.f19.common.utils.openPermissionSetting
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.common.utils.requestReadSmsPermission
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.pull_refresh.CustomPullToRefreshBox
import com.f19.designsystem.components.rememberDerivedState
import com.f19.designsystem.components.rememberSavableState
import com.f19.designsystem.components.sheet.CustomBottomSheet
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.message.presentation.BlockNumberConfirmDialog
import com.f19.message.presentation.ConfirmDeleteDialog
import com.f19.message.presentation.ConversationEvent
import com.f19.message.presentation.ConversationEventBus
import com.f19.message.presentation.EmptyMessageBackground
import com.f19.message.presentation.RequestDeletePermissionDialog
import com.f19.message.presentation.UnblockContactDialog
import com.f19.message.presentation.pinLock.unlock.UnlockMessagePinScreen
import com.f19.model.message.ConversationDomainEntity
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.f19.l10n.R.string as stringR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageListScreenV2(
    onNavigateToMessageDetail: (ConversationDomainEntity) -> Unit,
    onCreateMessage: () -> Unit,
    onClickSearch: () -> Unit,
    navigateToSetupMessageLock: () -> Unit,
    navigateToSettingMessageLock: () -> Unit,
    contact: String,
) {
    LocalBottomNavigationVisibility.current.value = true

    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val viewModel = hiltViewModel<MessageListViewModel>()

    val conversationPaginated = viewModel.paginatedConversation.collectAsLazyPagingItems()
    val selectedFilterCriteria =
        viewModel.selectedConversationFilterCriteria.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val isPINLockEnable = viewModel.isPINLockEnable.collectAsStateWithLifecycle()
    val isAuthenticated = viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val isShowUnlockMessagePinBottomSheet = rememberSavableState { !isAuthenticated.value }
    val unlockMessagePinBottomSheetState = rememberModalBottomSheetState(true) { false }

    val hasReadSmsPermission = rememberSavableState { hasReadSmsPermission(context) }
    val isDefaultSmsRole = rememberSavableState { isDefaultSmsApp(context) }
    val layoutDirection = LocalLayoutDirection.current

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasReadSmsPermission.value = granted
        if (granted) {
            conversationPaginated.refresh()
        }
    }
    val requestDefaultSmsRoleLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val granted = isDefaultSmsApp(context)
            isDefaultSmsRole.value = granted
            if (granted) {
                conversationPaginated.refresh()
            }
        }

    var isUserRefreshing by remember { mutableStateOf(false) }
    var isShowConfirmDeleteDialog by remember { mutableStateOf(false) }
    var isShowDeletePermissionDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showUnblockDialog by remember { mutableStateOf(false) }

    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedItems by remember { mutableStateOf(setOf<ConversationDomainEntity>()) }

    var processedContact by rememberSavableState { "" }
    var hasProcessedContact by remember(contact) {
        mutableStateOf(contact.isNotEmpty() && contact == processedContact)
    }

    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val isGrantedReadSmsPermission = hasReadSmsPermission(context)
                if (isGrantedReadSmsPermission != hasReadSmsPermission.value) {
                    hasReadSmsPermission.value = isGrantedReadSmsPermission
                    conversationPaginated.refresh()
                }
                isDefaultSmsRole.value = isDefaultSmsApp(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    DisposableEffect(context, isDefaultSmsRole) {
        if (!isDefaultSmsRole.value) {
            val contentResolver = context.contentResolver
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    conversationPaginated.refresh()
                }
            }

            contentResolver.registerContentObserver(
                Telephony.Sms.CONTENT_URI,
                true,
                observer
            )

            onDispose {
                contentResolver.unregisterContentObserver(observer)
            }
        } else {
            onDispose { }
        }
    }

    LaunchedEffect(conversationPaginated.loadState.refresh) {
        if (isUserRefreshing && conversationPaginated.loadState.refresh !is LoadState.Loading) {
            isUserRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        lifecycleOwner.safeCollectFlow(ConversationEventBus.events) { event ->
            when (event) {
                is ConversationEvent.ReceiveNewMessage -> {
                    conversationPaginated.refresh()
                }
            }
        }

        lifecycleOwner.safeCollectFlow(viewModel.isAuthenticated) {
            isShowUnlockMessagePinBottomSheet.value = it.not()
        }
    }

    LaunchedEffect(contact, isAuthenticated.value) {
        if (contact.isNotEmpty() && !hasProcessedContact && isAuthenticated.value) {
            hasProcessedContact = true
            processedContact = contact
            viewModel.processContact(contact)
            viewModel.conversation.first { it != null }?.let {
                onNavigateToMessageDetail(it)
            }
        }
    }

    if (isShowConfirmDeleteDialog) {
        ConfirmDeleteDialog(
            onConfirm = {
                if (!isDefaultSmsRole.value) {
                    isShowDeletePermissionDialog = true
                } else {
                    viewModel.deleteMessage(selectedItems)
                    isSelectionMode = false
                    selectedItems = setOf()
                }
                isShowConfirmDeleteDialog = false
            },
            onDismiss = {
                isShowConfirmDeleteDialog = false
            },
            isConversation = true
        )
    }

    if (isShowDeletePermissionDialog) {
        RequestDeletePermissionDialog(
            onConfirm = {
                requestDefaultSmsRole(context, requestDefaultSmsRoleLauncher) { result ->
                    isDefaultSmsRole.value = result
                }
                isShowDeletePermissionDialog = false
            },
            onDismiss = {
                isShowDeletePermissionDialog = false
            }
        )
    }

    if (showUnblockDialog) {
        UnblockContactDialog(
            onDismiss = { showUnblockDialog = false },
            onConfirmUnblock = {
                showUnblockDialog = false
                viewModel.unblockListPhoneNumber(selectedItems)
                isSelectionMode = false
                selectedItems = setOf()
                conversationPaginated.refresh()
            },
            isMultiple = true,
            numbersCount = selectedItems.size
        )
    }

    if (showBlockDialog) {
        BlockNumberConfirmDialog(
            onDismiss = { showBlockDialog = false },
            onConfirmBlock = {
                viewModel.blockListPhoneNumber(selectedItems)
                selectedItems = setOf()
                isSelectionMode = false
                showBlockDialog = false
                conversationPaginated.refresh()
            },
            isMultiple = selectedItems.size > 1,
            numbersCount = selectedItems.size
        )
    }

    CustomBottomSheet(
        modalSheetState = unlockMessagePinBottomSheetState,
        isShowBottomSheet = isShowUnlockMessagePinBottomSheet.value,
        onDismiss = {}
    ) {
        UnlockMessagePinScreen(
            onAuthenticated = viewModel::onAuthenticateSuccess,
            onCancelAuthenticate = {
                isShowUnlockMessagePinBottomSheet.value = false
            }
        )
    }

    if (isAuthenticated.value) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.White,
            floatingActionButton = {
                if (!isSelectionMode && (hasReadSmsPermission.value || isDefaultSmsRole.value)) {
                    FloatingActionButton(
                        onClick = {
                            onCreateMessage()
                        },
                        shape = CircleShape,
                        containerColor = Color(0xff24A85D),
                        modifier = Modifier
                            .size(51.dp)
                            .offset(y = (-90).dp),
                        elevation = FloatingActionButtonDefaults.elevation()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pencil),
                            contentDescription = "",
                            modifier = Modifier
                                .size(width = 26.dp, height = 22.dp)
                        )
                    }
                }
            },
            topBar = {
                var showDropdownMenu by remember { mutableStateOf(false) }

                MaxWidthRow(
                    modifier = Modifier
                        .padding(start = 8.dp, top = 32.dp),
                    horizontalArrangement = if (isSelectionMode) Arrangement.SpaceBetween else Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelectionMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                isSelectionMode = false
                                selectedItems = setOf()
                            }) {
                                Icon(
                                    painterResource(id = R.drawable.ic_close),
                                    contentDescription = "",
                                    tint = Color.Black
                                )
                            }
                            Text(
                                text = stringResource(
                                    stringR.conversationScreenTopBar_numberOfSelectedItem,
                                    selectedItems.size
                                ),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fzPoppins,
                                color = Color.Black
                            )
                        }

                        Row {
                            IconButton(
                                onClick = {
                                    if (selectedFilterCriteria.value != ConversationFilterCriteria.BLOCKED) showBlockDialog =
                                        true
                                    else showUnblockDialog = true
                                }) {
                                Icon(
                                    painterResource(id = R.drawable.ic_block2),
                                    contentDescription = "",
                                    tint = Color(0xFFE23744),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    isShowConfirmDeleteDialog = true
                                }) {
                                Icon(
                                    painterResource(id = R.drawable.ic_delete),
                                    contentDescription = "",
                                    tint = Color(0xFFE23744),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    } else {
                        Row {
                            IconButton(onClick = onClickSearch) {
                                Icon(
                                    painterResource(id = R.drawable.ic_message_search),
                                    contentDescription = "",
                                    tint = Color(0xFF292D32)
                                )
                            }
                            Box {
                                IconButton(onClick = { showDropdownMenu = true }) {
                                    Icon(
                                        painterResource(id = R.drawable.setting),
                                        contentDescription = "",
                                        tint = Color(0xFF292D32)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showDropdownMenu,
                                    onDismissRequest = { showDropdownMenu = false },
                                    modifier = Modifier
                                        .background(Color.White),
                                ) {
//                                DropdownMenuItem(
//                                    text = {
//                                        Row(
//                                            verticalAlignment = Alignment.CenterVertically
//                                        ) {
//                                            Icon(
//                                                painterResource(id = R.drawable.ic_message_block),
//                                                contentDescription = null,
//                                                modifier = Modifier.padding(end = 12.dp)
//                                            )
//                                            Text(
//                                                stringResource(id = stringR.messageSettingsOption_blockList),
//                                                fontFamily = fzPoppins,
//                                            )
//                                        }
//                                    },
//                                    onClick = {
//                                        showDropdownMenu = false
//                                        // TODO: Navigate to blocked list
//                                    }
//                                )
//
//                                DropdownMenuItem(
//                                    text = {
//                                        Row(
//                                            verticalAlignment = Alignment.CenterVertically
//                                        ) {
//                                            Icon(
//                                                painterResource(id = R.drawable.ic_message_clear_inbox),
//                                                contentDescription = null,
//                                                modifier = Modifier.padding(end = 12.dp)
//                                            )
//                                            Text(
//                                                stringResource(id = stringR.messageSettingsOption_deleteInbox),
//                                                fontFamily = fzPoppins,
//                                            )
//                                        }
//                                    },
//                                    onClick = {
//                                        showDropdownMenu = false
//                                        // TODO: Clear inbox
//                                    }
//                                )
//
//                                DropdownMenuItem(
//                                    text = {
//                                        Row(
//                                            verticalAlignment = Alignment.CenterVertically
//                                        ) {
//                                            Icon(
//                                                painterResource(id = R.drawable.ic_message_star),
//                                                contentDescription = null,
//                                                modifier = Modifier.padding(end = 12.dp)
//                                            )
//                                            Text(
//                                                stringResource(id = stringR.messageSettingsOption_starredMessages),
//                                                fontFamily = fzPoppins,
//                                            )
//                                        }
//                                    },
//                                    onClick = {
//                                        showDropdownMenu = false
//                                        // TODO: Show starred messages
//                                    }
//                                )
//
//                                if (isDefaultSmsRole.value.not())
//                                    DropdownMenuItem(
//                                        text = {
//                                            Row(
//                                                verticalAlignment = Alignment.CenterVertically
//                                            ) {
//                                                Icon(
//                                                    painterResource(id = R.drawable.ic_message_set_default),
//                                                    contentDescription = null,
//                                                    modifier = Modifier.padding(end = 12.dp)
//                                                )
//                                                Text(stringResource(id = stringR.messageSettingsOption_changeDefaultSmsApp))
//                                            }
//                                        },
//                                        onClick = {
//                                            showDropdownMenu = false
//                                            requestDefaultSmsRole(
//                                                context,
//                                                requestDefaultSmsRoleLauncher
//                                            ) {}
//                                        }
//                                    )
//
//                                DropdownMenuItem(
//                                    text = {
//                                        Row(
//                                            verticalAlignment = Alignment.CenterVertically
//                                        ) {
//                                            Icon(
//                                                painterResource(id = R.drawable.ic_message_archive),
//                                                contentDescription = null,
//                                                modifier = Modifier.padding(end = 12.dp)
//                                            )
//                                            Text(
//                                                stringResource(id = stringR.messageSettingsOption_archivedConversations),
//                                                fontFamily = fzPoppins,
//                                            )
//                                        }
//                                    },
//                                    onClick = {
//                                        showDropdownMenu = false
//                                        // TODO: Archived conversations
//                                    }
//                                )

                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    painterResource(id = R.drawable.ic_message_lock),
                                                    contentDescription = null,
                                                    modifier = Modifier.padding(end = 12.dp)
                                                )
                                                Text(
                                                    stringResource(id = stringR.messageSettingsOption_chatLockSettings),
                                                )
                                            }
                                        },
                                        onClick = {
                                            showDropdownMenu = false
                                            if (isPINLockEnable.value)
                                                navigateToSettingMessageLock()
                                            else
                                                navigateToSetupMessageLock()
                                        }
                                    )
//
//                                DropdownMenuItem(
//                                    text = {
//                                        Row(
//                                            verticalAlignment = Alignment.CenterVertically
//                                        ) {
//                                            Icon(
//                                                painterResource(id = R.drawable.ic_message_more_setting),
//                                                contentDescription = null,
//                                                modifier = Modifier.padding(end = 12.dp)
//                                            )
//                                            Text(
//                                                stringResource(id = stringR.messageSettingsOption_additionalSettings),
//                                                fontFamily = fzPoppins,
//                                            )
//                                        }
//                                    },
//                                    onClick = {
//                                        showDropdownMenu = false
//                                        // TODO: More settings
//                                    }
//                                )
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            MaxSizeColumn(
                modifier = Modifier
                    .padding(
                        start = padding.calculateStartPadding(layoutDirection),
                        end = padding.calculateStartPadding(layoutDirection),
                        top = padding.calculateTopPadding(),
                    )
            ) {
                if (!hasReadSmsPermission.value) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        border = BorderStroke(
                            2.dp,
                            Color(0xFFF68511)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(id = stringR.requestSmsPermissionCard_title),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = fzPoppins,
                                    color = Color.Black
                                )
                                Icon(
                                    painterResource(id = R.drawable.ic_sms_permission),
                                    contentDescription = "",
                                    tint = Color(0xFFF68511)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = stringResource(id = stringR.requestSmsPermissionCard_description),
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Start,
                                fontFamily = fzPoppins,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        requestReadSmsPermission(
                                            activity = activity,
                                            launcher = smsPermissionLauncher,
                                            onShowRationale = context::openPermissionSetting
                                        )
                                    }
                                ) {
                                    Text(
                                        text = stringResource(id = stringR.requestSmsPermissionCard_title),
                                        color = Color(0xFF15603E),
                                        fontSize = 14.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = ConversationFilterCriteria.entries
                        ) { criteria ->
                            val isSelected =
                                rememberDerivedState { selectedFilterCriteria.value == criteria }
                            ConversationFilterCriteriaChip(
                                criteria = criteria,
                                isSelected = isSelected.value,
                            ) {
                                viewModel.onSelectConversationFilterCriteria(criteria)
                                scope.launch {
                                    listState.scrollToItem(0)
                                }
                                selectedItems = setOf()
                                isSelectionMode = false
                            }
                        }
                    }

                    CustomPullToRefreshBox(
                        isRefreshing = isUserRefreshing,
                        onRefresh = {
                            isUserRefreshing = true
                            conversationPaginated.refresh()
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            state = listState
                        ) {
                            if (!isDefaultSmsRole.value) {
                                item {
                                    DefaultSmsWarning(
                                        context = LocalContext.current,
                                        smsRoleLauncher = requestDefaultSmsRoleLauncher
                                    )
                                }
                            }
                            if (conversationPaginated.itemCount == 0 && conversationPaginated.loadState.refresh !is LoadState.Loading) {
                                item {
                                    EmptyMessageBackground(contactDisplayName = "")
                                }
                            } else {
                                items(
                                    count = conversationPaginated.itemCount,
                                    key = conversationPaginated.itemKey { it.threadId }
                                ) { index ->
                                    val shouldShowDivider = rememberDerivedState(index) {
                                        conversationPaginated.itemCount > 1 && index != 0
                                    }
                                    conversationPaginated[index]?.let { conversation ->
                                        ConversationItem(
                                            conversation = conversation,
                                            isSelectionMode = isSelectionMode,
                                            shouldShowDivider = shouldShowDivider.value,
                                            isSelected = selectedItems.contains(
                                                conversation
                                            ),
                                            onClick = {
                                                if (isSelectionMode) {
                                                    selectedItems =
                                                        if (selectedItems.contains(conversation)
                                                        ) {
                                                            selectedItems - conversation
                                                        } else {
                                                            selectedItems + conversation
                                                        }
                                                    if (selectedItems.isEmpty()) {
                                                        isSelectionMode = false
                                                    }
                                                } else {
                                                    onNavigateToMessageDetail(conversation)
                                                }
                                            },
                                            onLongClick = {
                                                if (!isSelectionMode) {
                                                    isSelectionMode = true
                                                    selectedItems = setOf(conversation)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                            item {
                                Spacer(modifier = Modifier.height(120.dp))
                            }
                        }

                    }
                }
            }
        }
    } else {
        MaxSizeColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painterResource(R.drawable.img_lock_message),
                contentDescription = null,
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(id = stringR.conversationScreen_lockMessageCTA_title),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF333333),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(id = stringR.conversationScreen_lockMessageCTA_subtitle),
                fontSize = 14.sp,
                color = Color(0xFF333333),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    isShowUnlockMessagePinBottomSheet.value = true
                },
                contentPadding = PaddingValues(vertical = 16.dp, horizontal = 25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF24A85D),
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = stringResource(stringR.conversationScreen_lockMessageCTA_action),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ConversationItem(
    conversation: ConversationDomainEntity,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    shouldShowDivider: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val formattedTime = remember(conversation.date) {
        formatMessageTime(conversation.date, context)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE8F5E8) else Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        shape = RectangleShape
    ) {
        if (shouldShowDivider)
            HorizontalDivider(
                modifier = Modifier.padding(start = 84.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp)
            ) {
                AsyncImage(
                    model = conversation.avatarUri?.takeIf { it.isNotBlank() },
                    contentDescription = "",
                    placeholder = painterResource(id = R.drawable.avatar_placeholder),
                    error = painterResource(id = R.drawable.avatar_placeholder),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = conversation.contactName.ifBlank { conversation.address },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xCC000000),
                        fontFamily = fzPoppins,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = formattedTime,
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        color = Color(0x66000000)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = conversation.snippet.ifBlank { stringResource(id = stringR.messageItem_noMessageLabel) },
                        fontSize = 12.sp,
                        color = if (conversation.read) Color(0x66000000) else Color(0xFF131313),
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = fzPoppins,
                        modifier = Modifier.fillMaxWidth(0.7f),
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (isSelectionMode) {
                        Image(
                            painter = painterResource(id = if (isSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                            contentDescription = null,
                            modifier = Modifier
                                .size(17.dp)
                                .clickable { },
                        )
                    } else if (!conversation.read) {
                        Box(
                            modifier = Modifier
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE23744))
                        ) {
                            Text(
                                text = conversation.unreadCountAsString,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 8.sp,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DefaultSmsWarning(
    context: Context,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<Intent>,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFF24A85D))

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
        ) {

            Icon(
                painter = painterResource(id = R.drawable.ic_message_warning),
                contentDescription = "",
                modifier = Modifier.size(16.dp),
                tint = Color.Unspecified
            )


            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(id = stringR.defaultSMSWarningCard_title),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        color = Color.Black
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(id = com.f19.l10n.R.string.defaultSMSWarningCard_buttonText),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFE8310)
                    ),
                    modifier = Modifier.clickable {
                        requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                        }
                    }
                )
            }
        }
    }
}