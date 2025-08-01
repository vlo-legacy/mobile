package com.f19.call_log_all.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.call_log_all.ui.event.CallLogAllScreenEvent
import com.f19.call_log_all.ui.state.CallFilter
import com.f19.call_log_all.ui.viewmodel.CallLogAllScreenViewModel
import com.f19.call_log_all.utils.DateFormatter
import com.f19.resource.R
import com.f19.local.model.CallType
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallLogAllScreen(
    navController: NavController,
    viewModel: CallLogAllScreenViewModel,
    phoneNumber: String = "",
) {
    val state by viewModel.state.collectAsState()
    
    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.onEvent(CallLogAllScreenEvent.LoadCallLogs(phoneNumber))
        }
    }

    Scaffold(
        topBar = {
            CallLogHeader(
                contactName = state.contactName,
                contactInitial = state.contactInitial,
                onBackClick = { viewModel.onEvent(CallLogAllScreenEvent.NavigateBack) },
                onMenuClick = { viewModel.onEvent(CallLogAllScreenEvent.OpenMenu) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(paddingValues)
        ) {
            // Filter buttons
            FilterButtons(
                selectedFilter = state.selectedFilter,
                onFilterChanged = { filter ->
                    viewModel.onEvent(CallLogAllScreenEvent.FilterChanged(filter))
                }
            )
            
            // Call log list
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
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
    contactName: String,
    contactInitial: String,
    onBackClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Black
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            
            // Contact avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2196F3)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contactInitial,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // Contact info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = contactName,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lịch sử Cuộc gọi",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
            }
            
            // Menu button
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Menu",
                    tint = Color.White
                )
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
            text = "Tất cả",
            isSelected = selectedFilter == CallFilter.ALL,
            onClick = { onFilterChanged(CallFilter.ALL) }
        )
        FilterButton(
            text = "1 SIM 1",
            isSelected = selectedFilter == CallFilter.SIM1,
            onClick = { onFilterChanged(CallFilter.SIM1) }
        )
        FilterButton(
            text = "2 SIM 2",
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
        modifier = Modifier
//            .weight(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Color(0xFF2196F3) else Color.Transparent,
        border = if (!isSelected) {
            androidx.compose.foundation.BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f))
        } else null
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Phone,
                contentDescription = null,
                tint = if (isSelected) Color.White else Color.Gray,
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
        color = Color(0xFF1E1E1E)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = callLogGroup.dateLabel,
                color = Color.White.copy(alpha = 0.7f),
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

private fun getCallTypeText(type: CallType, count: Int): String {
    return when (type) {
        CallType.INCOMING -> "$count Cuộc gọi đến"
        CallType.OUTGOING -> "$count Cuộc gọi đi"
        CallType.MISSED -> "$count Cuộc gọi nhỡ"
        CallType.BLOCKED -> "$count Cuộc gọi bị chặn"
        CallType.REJECTED -> "$count Cuộc gọi từ chối"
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
            CallType.MISSED -> R.drawable.ic_call_missed to Color(0xffE23744)
            CallType.BLOCKED -> R.drawable.ic_call_blocked to Color(0xff6B7280)
            CallType.REJECTED -> R.drawable.ic_call_missed to Color(0xffE23744)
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
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = callLog.number,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
        
        // Time, duration and SIM icon
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = DateFormatter.formatTime(callLog.timestamp, Locale.getDefault()),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
            // Hiển thị duration nếu cuộc gọi có thời lượng và không phải missed/blocked
            if (callLog.duration > 0 && callLog.type !in listOf(CallType.MISSED, CallType.BLOCKED, CallType.REJECTED)) {
                Text(
                    text = formatDuration(callLog.duration),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }
        
        // SIM icon
        Spacer(modifier = Modifier.width(8.dp))
        val simIconRes = when (callLog.simSlot) {
            1 -> R.drawable.ic_simcard_1
            2 -> R.drawable.ic_simcard_2
            else -> R.drawable.ic_simcard_1
        }
        Icon(
            painter = painterResource(id = simIconRes),
            contentDescription = "SIM ${callLog.simSlot}",
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(16.dp)
        )
    }
}