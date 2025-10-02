package com.f19.view_profile.ui.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.local.model.CallLogEntry
import com.f19.local.model.CallType
import com.f19.resource.R
import fzPoppins

@Composable
fun CallHistoryRow(
    callLog: CallLogEntry,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(74.dp)
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(
                id = when (callLog.type) {
                    CallType.INCOMING -> R.drawable.ic_incoming_call
                    CallType.OUTGOING -> R.drawable.ic_outgoing_call
                    CallType.MISSED -> R.drawable.ic_call_missed
                    CallType.BLOCKED -> R.drawable.ic_call_blocked
                    CallType.REJECTED -> R.drawable.ic_call_refuse
                }
            ),
            contentDescription = null,
            tint = when (callLog.type) {
                CallType.INCOMING -> Color(0xff16A34A)
                CallType.OUTGOING -> Color(0xff16A34A)
                CallType.MISSED -> Color(0xff999999)
                CallType.BLOCKED -> Color(0xffE23744)
                CallType.REJECTED -> Color(0xffE23744)
            },
            modifier = Modifier.size(20.dp)
        )
        
        Spacer(modifier = Modifier.width(15.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = callLog.name.ifEmpty { callLog.number },
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xff1F2A37),
                )
            )
            Spacer(modifier= Modifier.size(5.dp))
            Text(
                text = when (callLog.type) {
                    CallType.INCOMING -> stringResource(id = com.f19.l10n.R.string.callLogAllScreen_menu_incomingCalls)
                    CallType.OUTGOING -> stringResource(id = com.f19.l10n.R.string.callLogAllScreen_menu_outgoingCalls)
                    CallType.MISSED -> stringResource(id = com.f19.l10n.R.string.callLogAllScreen_menu_missedCalls)
                    CallType.BLOCKED -> stringResource(id = com.f19.l10n.R.string.callLogAllScreen_menu_blockedCalls)
                    CallType.REJECTED -> stringResource(id = com.f19.l10n.R.string.callLogAllScreen_menu_cancelCalls)
                },
                style = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xff71717A),
                )
            )
        }
        
        // Thời gian
        Text(
            text = callLog.time,
            style = TextStyle(
                fontSize = 12.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0x99333333)
            )
        )
    }
}

@Composable
fun CallHistorySection(
    callLogs: List<CallLogEntry>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (callLogs.isNotEmpty()) {
            callLogs.forEachIndexed { index, callLog ->
                CallHistoryRow(callLog = callLog)
                if (index < callLogs.size - 1) {
                    Divider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = Color(0xFFE0E0E0)
                    )
                }
            }
        } else {
            Text(
                text = stringResource(id = com.f19.l10n.R.string.callLogAllScreen_emptyState),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0x99333333)
                ),
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}