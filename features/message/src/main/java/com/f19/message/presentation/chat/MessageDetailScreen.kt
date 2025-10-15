package com.f19.message.presentation.chat

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.f19.call_ui_handle.view.CallUiHandle
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.extensions.safeCollectFlow
import com.f19.common.utils.SmsUtils.isDefaultSmsApp
import com.f19.common.utils.formatDateSeparator
import com.f19.common.utils.requestDefaultSmsRole
import com.f19.designsystem.components.MaxWidthBox
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.rememberDerivedState
import com.f19.designsystem.components.rememberSavableState
import com.f19.designsystem.components.rememberState
import com.f19.designsystem.extensions.scrollToTop
import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.message.presentation.BlockNumberConfirmDialog
import com.f19.message.presentation.ConfirmDeleteDialog
import com.f19.message.presentation.ConversationEvent
import com.f19.message.presentation.ConversationEventBus
import com.f19.message.presentation.RequestDeletePermissionDialog
import com.f19.message.presentation.SmsEvent
import com.f19.message.presentation.SmsEventBus
import com.f19.message.presentation.UnblockContactDialog
import com.f19.resource.R
import fzPoppins
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageDetailScreen(
    threadId: Long,
    contactName: String?,
    contactAddress: String,
    onBackPressed: () -> Unit,
    onViewProfileClick: (String, String) -> Unit,
    onAddContactClick: () -> Unit
) {
    LocalBottomNavigationVisibility.current.value = false

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var isFocused by remember { mutableStateOf(false) }

    val viewModel =
        hiltViewModel<MessageDetailViewModel, MessageDetailViewModel.MessageDetailViewModelFactory>(
            creationCallback = { factory ->
                factory.create(threadId = threadId, recipientAddress = contactAddress)
            }
        )
    val messagesPaginated = viewModel.messagePaginated.collectAsLazyPagingItems()
    val chatUiState = viewModel.chatUiState.collectAsStateWithLifecycle()
    val isNumberBlocked = viewModel.isNumberBlocked.collectAsStateWithLifecycle()
    val messageText = rememberDerivedState {
        when (val state = chatUiState.value) {
            is ChatScreenUiState.OneSimState -> state.messageText
            is ChatScreenUiState.MultipleSimState -> state.messageText
            else -> ""
        }
    }

    val isDefaultSmsRole = rememberSavableState { isDefaultSmsApp(context) }
    val requestDefaultSmsRoleLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val granted = isDefaultSmsApp(context)
            isDefaultSmsRole.value = granted

        }
    val lazyListState = rememberLazyListState()
    val isButtonScrollLatestMessageVisible = rememberDerivedState {
        lazyListState.firstVisibleItemIndex > 3
    }

    var contactId by remember { mutableStateOf(0L) }

    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var isShowDeletePermissionDialog by remember { mutableStateOf(false) }
    var showCallUi by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        lifecycleOwner.safeCollectFlow(SmsEventBus.events) {
            when (it) {
                is SmsEvent.MessageStatusChanged -> {
                    if (it.recipientAddress == contactAddress) {
                        viewModel.onMessageStatusChanged(
                            messageId = it.messageId,
                            newStatus = it.status
                        )
                    }
                }
            }
        }
        contactId = viewModel.getContactId(contactAddress)
    }

    LaunchedEffect(Unit) {
        lifecycleOwner.safeCollectFlow(ConversationEventBus.events) { event ->
            when (event) {
                is ConversationEvent.ReceiveNewMessage -> {
                    viewModel.markMessagesAsRead(threadId)
                    messagesPaginated.refresh()
                }
            }
        }
    }

    LaunchedEffect(messagesPaginated.itemCount) {
        if (messagesPaginated.itemCount > 0) {
            scope.launch {
                lazyListState.scrollToTop()
            }
        }
    }

    var showDropdownMenu by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showUnblockDialog by remember { mutableStateOf(false) }
    var isDeleteConversation by remember { mutableStateOf(false) }

    val isBlocked = isNumberBlocked.value.dataOrNull ?: false

    val isShortCode = rememberDerivedState {
        when (val state = chatUiState.value) {
            is ChatScreenUiState.OneSimState -> state.isShortCode
            is ChatScreenUiState.MultipleSimState -> state.isShortCode
            else -> false
        }
    }

    val handleBackAction = {
        if (chatUiState.value.isSelectionMode) {
            viewModel.exitSelectionMode()
        } else {
            scope.launch {
                ConversationEventBus.postEvent(ConversationEvent.ReceiveNewMessage)
            }
            onBackPressed()
        }
    }

    BackHandler {
        handleBackAction()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
    ) {
        TopAppBar(
            title = {
                if (chatUiState.value.isSelectionMode) {
                    Text(
                        text = stringResource(
                            com.f19.l10n.R.string.conversationScreenTopBar_numberOfSelectedItem,
                            chatUiState.value.selectedItems.size
                        ),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = contactName?.takeIf { it.isNotEmpty() } ?: contactAddress,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = handleBackAction) {
                    Icon(
                        painterResource(if (chatUiState.value.isSelectionMode) R.drawable.ic_close else R.drawable.ic_back),
                        contentDescription = if (chatUiState.value.isSelectionMode) "Close" else "Back",
                        tint = Color(0xFF595959)
                    )
                }
            },
            actions = {
                if (chatUiState.value.isSelectionMode) {
                    IconButton(
                        onClick = {
                            if (isDefaultSmsRole.value) {
                                showDeleteConfirmDialog = true
                            } else {
                                isShowDeletePermissionDialog = true
                            }

                        }
                    ) {
                        Icon(
                            painterResource(id = R.drawable.ic_delete),
                            contentDescription = "",
                            tint = Color(0xFFE23744),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    if (!isShortCode.value) {
                        val hasSimCard = rememberDerivedState {
                            when (chatUiState.value) {
                                is ChatScreenUiState.ZeroSimState -> false
                                is ChatScreenUiState.OneSimState,
                                is ChatScreenUiState.MultipleSimState -> true

                                else -> false
                            }
                        }
                        IconButton(onClick = {
                            if (hasSimCard.value) {
                                showCallUi = true
                            } else {
                                Toast.makeText(
                                    context,
                                    context.getString(com.f19.l10n.R.string.chatScreen_blockChatCTA_noSimCard),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }) {
                            Icon(
                                painterResource(id = R.drawable.call2),
                                contentDescription = "Call",
                                tint = Color(0xFF595959)
                            )
                        }
                    }
                    Box {
                        IconButton(onClick = { showDropdownMenu = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "More options",
                                tint = Color(0xFF9E9E9E)
                            )
                        }

                        DropdownMenu(
                            expanded = showDropdownMenu,
                            onDismissRequest = { showDropdownMenu = false },
                            modifier = Modifier.background(Color.White),
                        ) {
                            if (!isShortCode.value && contactName.isNullOrEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                painterResource(id = R.drawable.ic_add_contact_dial_pad),
                                                contentDescription = null,
                                                modifier = Modifier.padding(end = 12.dp)
                                            )
                                            Text(stringResource(id = com.f19.l10n.R.string.messageDetailSettingsOption_addContact))
                                        }
                                    },
                                    onClick = {
                                        showDropdownMenu = false
                                        onAddContactClick()
                                    }
                                )
                            }
                            if (!isShortCode.value) {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                painterResource(id = R.drawable.ic_view_profile),
                                                contentDescription = null,
                                                modifier = Modifier.padding(end = 12.dp)
                                            )
                                            Text(stringResource(id = com.f19.l10n.R.string.messageDetailSettingsOption_viewProfile))
                                        }
                                    },
                                    onClick = {
                                        showDropdownMenu = false
                                        onViewProfileClick(
                                            contactAddress,
                                            contactId.toString()
                                        )
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            painterResource(id = R.drawable.ic_delete),
                                            contentDescription = null,
                                            modifier = Modifier.padding(end = 12.dp),
                                            tint = Color(0xFFE23744)
                                        )
                                        Text(stringResource(id = com.f19.l10n.R.string.messageDetailSettingsOption_deleteMessage))
                                    }
                                },
                                onClick = {
                                    showDropdownMenu = false
                                    if (isDefaultSmsRole.value) {
                                        showDeleteConfirmDialog = true
                                        isDeleteConversation = true
                                    } else {
                                        isShowDeletePermissionDialog = true
                                    }
                                }
                            )
                            if (isBlocked.not())
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                painterResource(id = R.drawable.ic_block2),
                                                contentDescription = null,
                                                modifier = Modifier.padding(end = 12.dp),
                                                tint = Color(0xFFE23744)
                                            )
                                            Text(stringResource(id = com.f19.l10n.R.string.messageDetailSettingsOption_blockNumber))
                                        }
                                    },
                                    onClick = {
                                        showDropdownMenu = false
                                        showBlockDialog = true
                                    }
                                )
                        }
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )

        HorizontalDivider()

        Box(
            contentAlignment = Alignment.BottomEnd,
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                ),
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(11.dp, alignment = Alignment.Bottom),
                state = lazyListState,
            ) {
                items(
                    count = messagesPaginated.itemCount,
                    key = messagesPaginated.itemKey {
                        when (it) {
                            is MessageUiModel.MessageItem -> "${it.messageEntity.id}_${it.messageEntity.date}"
                            is MessageUiModel.DateSeparator -> it.timeInMillis
                        }
                    }
                ) { index ->
                    messagesPaginated[index]?.let { message ->
                        when (message) {
                            is MessageUiModel.MessageItem -> {
                                val isSelected = rememberDerivedState {
                                    chatUiState.value.selectedItems.any { it.id == message.messageEntity.id }
                                }
                                MessageBubble(
                                    message = message,
                                    isSelectionMode = chatUiState.value.isSelectionMode,
                                    isSelected = isSelected.value,
                                    onClickRetrySendMsg = {
                                        viewModel.resendMessage(message.messageEntity)
                                    },
                                    onClick = {
                                        if (chatUiState.value.isSelectionMode) {
                                            viewModel.toggleMessageSelection(message.messageEntity)
                                        }
                                    },
                                    onLongClick = {
                                        if (!chatUiState.value.isSelectionMode) {
                                            viewModel.enterSelectionMode(message.messageEntity)
                                        }
                                    }
                                )
                            }

                            is MessageUiModel.DateSeparator -> DateSeparator(timeInMillis = message.timeInMillis)
                        }
                    }
                }
            }

            if (isButtonScrollLatestMessageVisible.value)
                IconButton(onClick = {
                    scope.launch { lazyListState.scrollToTop() }
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_up_circle),
                        contentDescription = "",
                        tint = Color.Unspecified,
                    )
                }
        }

        if (isBlocked) {
            BlockedNumberMessageArea(
                contactName = contactName,
                contactAddress = contactAddress,
                onUnblockClick = { showUnblockDialog = true }
            )
        }

        MaxWidthRow(
            modifier = Modifier
                .padding(
                    vertical = 8.dp,
                    horizontal = 16.dp,
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (val uiState = chatUiState.value) {
                is ChatScreenUiState.ZeroSimState -> {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.chatScreen_blockChatCTA_noSimCard),
                        color = Color(0xFF969696),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is ChatScreenUiState.OneSimState if uiState.isShortCode -> {
                    ShortCodeBlockText()
                }

                is ChatScreenUiState.MultipleSimState if uiState.isShortCode -> {
                    ShortCodeBlockText()
                }

                else -> {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicTextField(
                            value = messageText.value,
                            onValueChange = viewModel::updateMessageText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = when{
                                        isFocused -> Color(0xFF24A85D)
                                        else -> Color.Gray
                                    },
                                    shape = RoundedCornerShape(32.dp)
                                )
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .onFocusChanged { focusState ->
                                    isFocused = focusState.isFocused
                                },
                            maxLines = 5,
                            textStyle = TextStyle(
                                fontSize = 18.sp,
                                color = Color.Black
                            ),
                            decorationBox = { innerTextField ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (chatUiState.value is ChatScreenUiState.MultipleSimState) {
                                        Spacer(Modifier.width(40.dp))
                                    }
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (messageText.value.isEmpty()) {
                                            Text(
                                                text = stringResource(id = com.f19.l10n.R.string.chatScreen_chatBoxInput_hint),
                                                fontSize = 18.sp,
                                                color = Color(0x33000000),
                                            )
                                        }
                                        innerTextField()
                                    }
                                    Spacer(Modifier.width(48.dp))
                                }
                            }
                        )


                        if (chatUiState.value is ChatScreenUiState.MultipleSimState) {
                            IconButton(
                                onClick = viewModel::onSelectSimCard,
                                modifier = Modifier.align(Alignment.BottomStart)
                                    .padding(start = 10.dp, bottom = 10.dp)
                                    .size(40.dp),
                            ) {
                                Icon(
                                    painter = painterResource(
                                        when ((chatUiState.value as ChatScreenUiState.MultipleSimState).selectedSimCard.simSlotIndex) {
                                            0 -> R.drawable.ic_sim1_ct
                                            1 -> R.drawable.ic_sim2_ct
                                            else -> R.drawable.ic_sim1_ct
                                        }
                                    ),
                                    contentDescription = "Select SIM",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        FloatingActionButton(
                            onClick = {
                                if (isDefaultSmsRole.value) {
                                    viewModel.sendMessage()
                                } else {
                                     requestDefaultSmsRole(context, requestDefaultSmsRoleLauncher) {}
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 10.dp, bottom = 10.dp)
                                .size(40.dp),
                            containerColor = Color(0xFF4CAF50),
                            shape = CircleShape,
                        ) {
                            Icon(
                                painterResource(id = R.drawable.ic_send_mess),
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBlockDialog) {
        BlockNumberConfirmDialog(
            onDismiss = { showBlockDialog = false },
            onConfirmBlock = {
                showBlockDialog = false
                viewModel.blockPhoneNumber()
            }
        )
    }

    if (showUnblockDialog) {
        UnblockContactDialog(
            contactName = contactName,
            contactAddress = contactAddress,
            onDismiss = { showUnblockDialog = false },
            onConfirmUnblock = {
                showUnblockDialog = false
                viewModel.unblockPhoneNumber()
            }
        )
    }

    if (showDeleteConfirmDialog) {
        ConfirmDeleteDialog(
            onConfirm = {
                if (isDeleteConversation) {
                    viewModel.deleteConversation()
                    scope.launch {
                        ConversationEventBus.postEvent(ConversationEvent.ReceiveNewMessage)
                    }
                    isDeleteConversation = false
                    onBackPressed()
                } else {
                    viewModel.deleteSelectedMessages()
                    messagesPaginated.refresh()
                }
                showDeleteConfirmDialog = false
            },
            onDismiss = {
                showDeleteConfirmDialog = false
            },
            isConversation = isDeleteConversation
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
    if (showCallUi) {
        CallUiHandle(
            phoneNumber = contactAddress,
            onDismiss = { showCallUi = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShortCodeBlockText() {
    val isShowDialogLearnMore = rememberState { false }
    Text(
        text = buildAnnotatedString {
            append(stringResource(id = com.f19.l10n.R.string.chatScreen_blockChatCTA_shortCode_description))
            append(" ")
            withLink(
                LinkAnnotation.Clickable(
                    tag = "LearnMore",
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = Color(0xFF24A85D),
                            fontFamily = fzPoppins,
                            textDecoration = TextDecoration.Underline,
                        )
                    )
                ) { isShowDialogLearnMore.value = true },
            ) {
                append(stringResource(id = com.f19.l10n.R.string.chatScreen_blockChatCTA_shortCode_action))
            }
        },
        color = Color(0xFF969696),
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    if (isShowDialogLearnMore.value)
        AlertDialog(
            onDismissRequest = {
                isShowDialogLearnMore.value = false
            },
            text = {
                Text(
                    text = stringResource(id = com.f19.l10n.R.string.chatScreen_shortCodeLearnMoreDialog_content),
                    fontSize = 14.sp,
                    color = Color(0xFF131313),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { isShowDialogLearnMore.value = false }
                ) {
                    Text(
                        text = "OK",
                        fontSize = 14.sp,
                        color = Color(0xFF24A85D),
                    )
                }
            },
        )
}

@Composable
private fun MessageBubble(
    message: MessageUiModel.MessageItem,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClickRetrySendMsg: () -> Unit,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
) {
    val isFromUser = remember(message.messageEntity.direction) {
        message.messageEntity.direction == MessageDetailEntity.Direction.OUTGOING
    }
    val formattedTime =
        remember(message.messageEntity.date) { formatMessageTime(message.messageEntity.date) }
    val haptic = LocalHapticFeedback.current

    val bubbleShape = remember(isFromUser) {
        if (isFromUser) {
            RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 0.dp,
                bottomStart = 20.dp,
                bottomEnd = 20.dp
            )
        } else {
            RoundedCornerShape(
                topStart = 0.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 20.dp
            )
        }
    }

    val backgroundModifier = remember(isFromUser, isSelected, bubbleShape) {
        if (isFromUser) {
            Modifier
                .background(
                    color = if (isSelected) Color(0xFFE8F5E8) else Color(0xFFD0FECF),
                    shape = bubbleShape
                )
        } else {
            Modifier
                .background(
                    color = if (isSelected) Color(0xFFE8F5E8) else Color(0xFFF4F4F4),
                    shape = RoundedCornerShape(
                        topStart = 0.dp,
                        topEnd = 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
        }
    }
    MaxWidthColumn(horizontalAlignment = Alignment.End) {
        MaxWidthRow(
            horizontalArrangement = if (isFromUser) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                )
        ) {
            if (isSelectionMode && !isFromUser) {
                Icon(
                    painter = painterResource(
                        id = if (isSelected) R.drawable.ic_select else R.drawable.ic_deselect
                    ),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp, top = 4.dp),
                    tint = Color.Unspecified
                )
            }

            if (message.messageEntity.status == MessageDetailEntity.Status.FAILED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onClickRetrySendMsg) {
                        Icon(
                            painterResource(id = R.drawable.ic_update_spam),
                            contentDescription = "Error",
                            tint = Color(0xFFE23744),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(weight = 1f, fill = false)
                    .then(backgroundModifier)
                    .clip(bubbleShape)
                    .padding(10.dp)
            ) {
                val inlineContentSimIconId = remember { "inlineContentSimIcon" }
                Text(
                    text = message.messageEntity.body,
                    color = Color(0xFF131313),
                    fontSize = 14.sp,
                )
                Text(
                    text = buildAnnotatedString {
                        if (message.simType != MessageUiModel.MessageItem.SIMType.NONE) {
                            appendInlineContent(inlineContentSimIconId, "[iconSim]")
                            append(" ")
                        }
                        append(formattedTime)
                    },
                    inlineContent = mapOf(
                        inlineContentSimIconId to InlineTextContent(
                            placeholder = Placeholder(
                                width = 8.sp,
                                height = 8.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                            ),
                            children = {
                                Icon(
                                    painter = painterResource(
                                        id = when (message.simType) {
                                            MessageUiModel.MessageItem.SIMType.SIM2 -> R.drawable.ic_simcard_2
                                            else -> R.drawable.ic_simcard_1
                                        }
                                    ),
                                    contentDescription = "",
                                    tint = Color.Unspecified,
                                )
                            }
                        )
                    ),
                    color = Color(0xFF8E8E93),
                    fontSize = 8.sp,
                    lineHeight = 16.sp
                )
            }

            if (isSelectionMode && isFromUser) {
                Icon(
                    painter = painterResource(
                        id = if (isSelected) R.drawable.ic_select else R.drawable.ic_deselect
                    ),
                    contentDescription = null,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    tint = Color.Unspecified
                )
            }
        }
        when (message.messageEntity.status) {
            MessageDetailEntity.Status.PENDING -> {
                val inlineContentSendingIconId = remember { "inlineContentSendingIcon" }
                Text(
                    text = buildAnnotatedString {
                        appendInlineContent(inlineContentSendingIconId, "[iconPending]")
                        append(" ")
                        append(stringResource(id = com.f19.l10n.R.string.chatScreen_messageSentStatus_pending))
                    },
                    inlineContent = mapOf(
                        inlineContentSendingIconId to InlineTextContent(
                            placeholder = Placeholder(
                                width = 10.sp,
                                height = 10.sp,
                                placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                            ),
                            children = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_pending),
                                    contentDescription = "",
                                    tint = Color.Unspecified
                                )
                            }
                        )
                    ),
                    color = Color(0xFF8E8E93),
                    fontSize = 10.sp,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .background(
                            color = Color(0xFFF4F4F4),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Color(0xFFEDEDED),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(
                            vertical = 6.dp,
                            horizontal = 8.dp
                        )
                )
            }

            MessageDetailEntity.Status.FAILED -> {
                Text(
                    text = stringResource(id = com.f19.l10n.R.string.chatScreen_messageSentStatus_fail),
                    color = Color(0xFFE23744),
                    fontSize = 10.sp,
                )
            }

            else -> {}
        }
    }
}

@Composable
private fun DateSeparator(timeInMillis: Long) {
    val context = LocalContext.current
    val formattedDate =
        remember(timeInMillis) { formatDateSeparator(timestamp = timeInMillis, context = context) }
    MaxWidthBox(contentAlignment = Alignment.Center) {
        Text(
            text = formattedDate,
            color = Color(0xFF606060),
            fontSize = 10.sp,
            lineHeight = 16.sp,
            modifier = Modifier
                .background(
                    color = Color(0xFFE3E3E3),
                    shape = RoundedCornerShape(100.dp)
                )
                .padding(
                    vertical = 4.dp,
                    horizontal = 20.dp
                )
        )
    }
}

private fun formatMessageTime(timestamp: Long): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
}

@Composable
private fun BlockedNumberMessageArea(
    contactName: String?,
    contactAddress: String,
    onUnblockClick: () -> Unit
) {
    MaxWidthColumn(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = com.f19.l10n.R.string.chatScreen_blockNumberBanner_title),
            fontSize = 12.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF595959),
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(id = com.f19.l10n.R.string.chatScreen_blockNumberBanner_subtitle),
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = Color(0xFF595959),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onUnblockClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFD0FECF),
                contentColor = Color(0xFF15603E)
            ),
            shape = RoundedCornerShape(100.dp),
            contentPadding = PaddingValues(vertical = 7.dp),
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_unblock),
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = stringResource(id = com.f19.l10n.R.string.chatScreen_blockNumberBanner_actionButton),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

