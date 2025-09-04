package com.f19.general_setting.contact_request_detail.ui.view.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.f19.model.response.GetContactHistoryRequestDomainEntity
import com.f19.resource.R
import fzPoppins

// Helper functions for status handling
private fun getStatusIcon(status: String?) = when (status?.uppercase()) {
    "ACCEPTED" -> Icons.Default.Check
    "REJECTED" -> Icons.Default.Close
    else -> Icons.Default.Send
}

private fun getStatusText(status: String?) = when (status?.uppercase()) {
    "ACCEPTED" -> com.f19.l10n.R.string.cr_accepted
    "REJECTED" -> com.f19.l10n.R.string.cr_refused
    else -> com.f19.l10n.R.string.cr_request_sented
}

private fun getStatusColor(status: String?) = when (status?.uppercase()) {
    "ACCEPTED" -> Color(0xFF24A85D)
    "REJECTED" -> Color(0xFFE53E3E)
    else -> Color(0xFFFF9800)
}

private fun getStatusBackgroundColor(status: String?) = when (status?.uppercase()) {
    "ACCEPTED" -> Color(0xFFE8F5E8)
    "REJECTED" -> Color(0xFFFEE8E8)
    else -> Color(0xFFFFF8E1)
}

@Composable
fun RequestHistoryItem(
    contactRequest: GetContactHistoryRequestDomainEntity.ContactHistoryRequestItemDomainEntity,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(if (contactRequest.direction == "INCOMING") contactRequest.requesterImg else contactRequest.targetImg ?: "")
                        .crossfade(true)
                        .build(),
                    imageLoader = ImageLoader.Builder(LocalContext.current)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Avatar",
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.ic_avatar),
                    error = painterResource(R.drawable.ic_avatar),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Name and Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (contactRequest.direction == "INCOMING") {
                        contactRequest.requesterName
                    } else {
                        contactRequest.targetName
                    },
                    style = TextStyle(
                        fontFamily = fzPoppins,
                        fontSize = 16.sp,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF131313)
                    ),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Status Badge
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .background(
                        color = getStatusBackgroundColor(contactRequest.status),
                        shape = RoundedCornerShape(5.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = getStatusIcon(contactRequest.status),
                        contentDescription = "Status Icon",
                        tint = getStatusColor(contactRequest.status),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(id = getStatusText(contactRequest.status)),
                        style = TextStyle(
                            fontFamily = fzPoppins,
                            color = Color(0xFF131313),
                            fontSize = 12.sp,
                            fontWeight = FontWeight(400),
                        )
                    )
                }
            }
        }

        Divider(
            color = Color(0xFFF5F5F5),
            thickness = 1.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
