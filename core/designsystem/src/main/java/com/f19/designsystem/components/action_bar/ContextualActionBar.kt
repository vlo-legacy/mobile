package com.f19.designsystem.components.action_bar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.f19.resource.R

@Composable
fun ContextualActionBar(
    selectedCount: Int,
    isSelectedAll: Boolean,
    onClose: () -> Unit,
    onPin: () -> Unit,
    onReport: () -> Unit,
    onBlock: () -> Unit,
    onDelete: () -> Unit,
    onSelectAll: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(56.dp)
        ) {
            Spacer(Modifier.width(20.dp))
            Image(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.size(12.dp).clickable(onClick = onClose)
            )
            Text(
                text = stringResource(com.f19.l10n.R.string.contextualActionBar_selectedItems, selectedCount),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 33.dp)
            )
            Spacer(Modifier.weight(1f))
//            Image(
//                painter = painterResource(R.drawable.ic_pin),
//                contentDescription = null,
//                modifier = Modifier.clickable(onClick = onPin)
//            )
//            Spacer(Modifier.width(18.dp))
//            Image(
//                painter = painterResource(R.drawable.ic_mess_eye),
//                contentDescription = null,
//                modifier = Modifier.clickable(onClick = onReport)
//            )
//            Spacer(Modifier.width(18.dp))
            Image(
                painter = painterResource(R.drawable.ic_block),
                contentDescription = null,
                modifier = Modifier.clickable(onClick = onBlock)
            )
            Spacer(Modifier.width(18.dp))
            Image(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = null,
                modifier = Modifier.clickable(onClick = onDelete)
            )
            Spacer(Modifier.width(18.dp))
            Image(
                painter = painterResource(id = if(isSelectedAll) R.drawable.ic_select else R.drawable.ic_deselect),
                contentDescription = null,
                modifier = Modifier.clickable(onClick = onSelectAll)
            )
            Spacer(Modifier.width(20.dp))
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x22000000), Color.Transparent),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )
    }
}
