package com.f19.phone.ui.view.component.blocked_contacts

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.common.utils.AvatarColorUtils
import com.f19.model.response.BlockedContactToDB
import com.f19.resource.R
import fzPoppins
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BlockContactCard(blockedNumber: BlockedContactToDB, actionClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = {
                actionClick()
                Log.d("TEST","CÓ NHẤN")
            })
            .padding(start = 20.dp, end = 20.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(
                    Color.Transparent
                )
                .padding(
                    top = 12.dp,
                    bottom = 0.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box {
                val firstLetter = blockedNumber.fileAs?.firstOrNull() ?: '#'
                val backgroundColor = AvatarColorUtils.getAvatarColorForLetter(firstLetter)
                val textColor = AvatarColorUtils.getAvatarTextColorForLetter(firstLetter)

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(backgroundColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = firstLetter.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = textColor,
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    (if (blockedNumber.fileAs?.isEmpty() ?: "".isEmpty()) {
                        blockedNumber.primaryPhone
                    } else {
                        blockedNumber.fileAs
                    }).toString(),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF131313),

                        )
                )
                Spacer(modifier = Modifier.size(4.dp))

                Row {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_block2),
                        contentDescription = null,
                        tint = Color.Unspecified
                    )

                    Text(
                        " · ${blockedNumber.primaryPhone}",
                        style = TextStyle(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = fzPoppins,
                            color = Color(0xFF595959),
                        )
                    )
                }
            }

            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
        Spacer(modifier = Modifier.size(13.5.dp))

        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
    }
}

private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp)
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(date)
}