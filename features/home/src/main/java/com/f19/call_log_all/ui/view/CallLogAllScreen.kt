package com.f19.call_log_all.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.navigation.NavController
import com.f19.call_log_all.ui.event.CallLogAllScreenEvent
import com.f19.call_log_all.ui.state.CallFilter
import com.f19.call_log_all.ui.viewmodel.CallLogAllScreenViewModel
import com.f19.call_log_all.utils.DateFormatter
import com.f19.resource.R
import com.f19.local.model.CallType
import java.util.*
import androidx.compose.material3.Icon
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import coil.request.ImageRequest
import com.f19.call_log_all.ui.state.CallLogAllScreenState
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.textfield.SearchMenuItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallLogAllScreen(
    phoneNumber: String = "",
    onBackPressed: () -> Unit,

) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<CallLogAllScreenViewModel>()

    val state by viewModel.state.collectAsState()

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.setPhone(phoneNumber)
            viewModel.onEvent(CallLogAllScreenEvent.LoadCallLogs(phoneNumber))
        }
    }

    Scaffold(
//        containerColor = Color.White,
        topBar = {
            CallLogHeader(
                state=state,
                contactName = state.contactName,
                contactInitial = state.contactInitial,
                onBackClick =  onBackPressed,
                onMenuClick = { viewModel.onEvent(CallLogAllScreenEvent.OpenMenu) },
                onMenuDismiss = { viewModel.onEvent(CallLogAllScreenEvent.CloseMenu) },
                isMenuExpanded = state.isMenuExpanded,
                onEvent = { viewModel.onEvent(it) },
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filter buttons - chỉ hiển thị khi có 2 SIM
            if (state.simAccounts.size >= 2) {
                FilterButtons(
                    selectedFilter = state.selectedFilter,
                    onFilterChanged = { filter ->
                        viewModel.onEvent(CallLogAllScreenEvent.FilterChanged(filter))
                    }
                )
            }

            // Call log list
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF24A85D))
                }
            } else if (state.callLogs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                            text = stringResource(com.f19.l10n.R.string.callLogAllScreen_emptyState),
                            color = Color.Gray.copy(alpha = 0.8f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.callLogs) { callLogGroup ->
                        CallLogGroupItem(callLogGroup = callLogGroup)
                    }
                }
            }
        }
    }
}

@Composable
private fun CallLogHeader(
    state:CallLogAllScreenState,
    contactName: String,
    contactInitial: String,
    onBackClick: () -> Unit,
    onMenuClick: () -> Unit,
    onMenuDismiss: () -> Unit,
    isMenuExpanded: Boolean,
    onEvent: (CallLogAllScreenEvent) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
//                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(com.f19.l10n.R.string.callLogAllScreen_contentDescription_back),
                    tint = Color.Black
                )
            }

            Spacer(modifier = Modifier.size(20.dp))

            // Contact avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                if (state.contactPhotoUri != null && state.contactPhotoUri.isNotEmpty()) {
                    // Hiển thị ảnh contact nếu có
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("${state.contactPhotoUri}")
                            .crossfade(true)
                            .build(),
                        contentDescription = stringResource(com.f19.l10n.R.string.callLogAllScreen_contentDescription_contactPhoto),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        error = painterResource(R.drawable.ic_missed_call), // fallback icon
                        placeholder = painterResource(R.drawable.ic_missed_call) // loading icon
                    )
                } else {
                    // Hiển thị initial nếu không có ảnh
                    Text(
                        text = contactInitial,
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Contact info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = contactName,
                    color = Color.Black,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(com.f19.l10n.R.string.callLogAllScreen_header_callHistory),
                    color = Color.Black.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
            }

            // Menu button với Box làm anchor
            Box {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(com.f19.l10n.R.string.callLogAllScreen_contentDescription_menu),
                        tint = Color.Black
                    )
                }
                DropdownMenu(
                    containerColor = Color.White,
                    expanded = isMenuExpanded,
                    onDismissRequest = onMenuDismiss,
                ) {
                    SearchMenuItem(
                        icon = R.drawable.ic_outgoing_call, // mũi tên lên xanh
                        text = stringResource(com.f19.l10n.R.string.callLogAllScreen_menu_outgoingCalls)
                    ) {
                        onEvent(CallLogAllScreenEvent.SetUpPageOutgoing)
                    }

                    SearchMenuItem(
                        icon = R.drawable.ic_incoming_call, // mũi tên xuống xanh
                        text = stringResource(com.f19.l10n.R.string.callLogAllScreen_menu_incomingCalls)
                    ) {
                        onEvent(CallLogAllScreenEvent.SetUpPageIncoming)
                    }

                    SearchMenuItem(
                        icon = R.drawable.ic_missed_call, // tick đỏ
                        text = stringResource(com.f19.l10n.R.string.callLogAllScreen_menu_missedCalls)
                    ) {
                        onEvent(CallLogAllScreenEvent.SetUpPageMissed)
                    }

                    SearchMenuItem(
                        icon = R.drawable.ic_number_has_been_blocked, // biển cấm
                        text = stringResource(com.f19.l10n.R.string.callLogAllScreen_menu_blockedCalls),
                    ) {
                        onEvent(CallLogAllScreenEvent.SetUpPageBlocked)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterButtons(
    selectedFilter: CallFilter,
    onFilterChanged: (CallFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterButton(
            text = stringResource(com.f19.l10n.R.string.callLogAllScreen_filter_all),
            isSelected = selectedFilter == CallFilter.ALL,
            onClick = { onFilterChanged(CallFilter.ALL) }
        )
        FilterButton(
            text = stringResource(com.f19.l10n.R.string.callLogAllScreen_filter_sim1),
            isSelected = selectedFilter == CallFilter.SIM1,
            onClick = { onFilterChanged(CallFilter.SIM1) }
        )
        FilterButton(
            text = stringResource(com.f19.l10n.R.string.callLogAllScreen_filter_sim2),
            isSelected = selectedFilter == CallFilter.SIM2,
            onClick = { onFilterChanged(CallFilter.SIM2) }
        )
    }
}

@Composable
private fun FilterButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.height(32.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(100.dp),
        color =
        if (isSelected)
            Color(0xFF24A85D)
        else Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (isSelected) Color.Transparent else Color(0xFF24A85D)
        ),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.call),
                contentDescription = null,
                tint = if (isSelected) Color(0xffffffff) else Color(
                    0xff24A85D
                ),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                color = if (isSelected) Color.White else Color.Gray,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun CallLogGroupItem(callLogGroup: com.f19.call_log_all.ui.state.CallLogGroup) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            color = Color(0x1A000000),
//            shape = RoundedCornerShape(20.dp)
        ),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = callLogGroup.dateLabel,
                color = Color.Black.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            callLogGroup.calls.forEach { callLog ->
                CallLogItem(callLog = callLog)
                if (callLog != callLogGroup.calls.last()) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun getCallTypeText(type: CallType, count: Int): String {
    return when (type) {
        CallType.INCOMING -> stringResource(com.f19.l10n.R.string.callLogAllScreen_callType_incoming, count)
        CallType.OUTGOING -> stringResource(com.f19.l10n.R.string.callLogAllScreen_callType_outgoing, count)
        CallType.MISSED -> stringResource(com.f19.l10n.R.string.callLogAllScreen_callType_missed, count)
        CallType.BLOCKED -> stringResource(com.f19.l10n.R.string.callLogAllScreen_callType_blocked, count)
        CallType.REJECTED -> stringResource(com.f19.l10n.R.string.callLogAllScreen_callType_rejected, count)
    }
}

private fun formatDuration(seconds: Int): String {
    return when {
        seconds < 60 -> "${seconds}s"
        seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
        else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
    }
}

@Composable
private fun CallLogItem(callLog: com.f19.local.model.CallLogEntry) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Call type icon
        val (iconRes, iconColor) = when (callLog.type) {
            CallType.INCOMING -> R.drawable.ic_incoming_call to Color(0xff16A34A)
            CallType.OUTGOING -> R.drawable.ic_outgoing_call to Color(0xff16A34A)
            CallType.MISSED -> R.drawable.ic_missed_call to Color(0xff999999)
            CallType.BLOCKED -> R.drawable.ic_number_has_been_blocked to Color(0xffE23744)
            CallType.REJECTED -> R.drawable.ic_call_refuse to Color(0xffE23744)
        }

        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp)
        )

        // Call details
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = getCallTypeText(callLog.type, callLog.count),
                color = Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row (verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,){
                val simIconRes = when (callLog.simSlot) {
                    1 -> R.drawable.ic_simcard_1
                    2 -> R.drawable.ic_simcard_2
                    else -> R.drawable.ic_simcard_1
                }
                Icon(
                    painter = painterResource(id = simIconRes),
                    contentDescription = if (callLog.simSlot == 1) stringResource(com.f19.l10n.R.string.callLogAllScreen_contentDescription_sim1) else stringResource(com.f19.l10n.R.string.callLogAllScreen_contentDescription_sim2),
                    tint = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = callLog.number,
                    color = Color.Black.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }

        // Time, duration and SIM icon
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = DateFormatter.formatTime(callLog.timestamp, Locale.getDefault()),
                color = Color.Black.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
            // Hiển thị duration nếu cuộc gọi có thời lượng và không phải missed/blocked
            if (callLog.duration > 0 && callLog.type !in listOf(
                    CallType.MISSED,
                    CallType.BLOCKED,
                    CallType.REJECTED
                )
            ) {
                Text(
                    text = formatDuration(callLog.duration),
                    color = Color.Black.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }

    }
}