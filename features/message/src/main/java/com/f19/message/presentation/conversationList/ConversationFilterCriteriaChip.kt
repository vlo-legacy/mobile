package com.f19.message.presentation.conversationList

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.l10n.R as L10nR

@Composable
internal fun ConversationFilterCriteriaChip(
    criteria: ConversationFilterCriteria,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val backgroundColor = animateColorAsState(if (isSelected) Color(0xFF24A85D) else Color(0xFFEFEFEF))
    val textColor = animateColorAsState(if (isSelected) Color.White else Color(0xFF212121))

    Text(
        text = stringResource(
            when (criteria) {
                ConversationFilterCriteria.INBOX -> L10nR.string.conversationScreen_filterCriteria_inbox
                ConversationFilterCriteria.UNREAD -> L10nR.string.conversationScreen_filterCriteria_unread
                ConversationFilterCriteria.BLOCKED -> L10nR.string.conversationScreen_filterCriteria_blocked
            }
        ),
        fontSize = 14.sp,
        color = textColor.value,
        modifier = Modifier
            .clip(shape = RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .background(
                color = backgroundColor.value,
            )
            .padding(
                vertical = 5.dp,
                horizontal = 10.dp
            )
    )
}