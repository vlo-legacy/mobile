package com.f19.view_profile.ui.view.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun CallHistoryRow(icon: ImageVector,) {
//    val (icon, tint) = when (record.type) {
//        CallType.INCOMING -> Icons.Default.Call to Color(0xFF4CAF50)
//        CallType.MISSED   -> Icons.Default.CallMissed to Color(0xFFF44336)
//        CallType.OUTGOING -> Icons.Default.CallMade to Color(0xFF4CAF50)
//        CallType.REJECTED -> Icons.Default.CallEnd to Color.Gray
//    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(icon, contentDescription = null, )
        Spacer(Modifier.width(8.dp))
        Text("record.date", modifier = Modifier.weight(1f))
        Text("record.time", style = MaterialTheme.typography.bodySmall)
    }
}