package com.f19.designsystem.components.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Model cho mỗi item
data class InfoListItem(
    val title: String,
    val value: String? = null,           // null = item 1 dòng, != null = item 2 dòng
    val leadingIcon: Painter? = null,    // Icon bên trái
    val trailingIcon: Painter? = null,   // Icon bên phải
    val onClick: (() -> Unit)? = null
)

@Composable
fun InfoListItemRow(
    item: InfoListItem,
    showDividerBelow: Boolean = true,
    dividerColor: Color = Color(0xFFE0E0E0),
    titleTextStyle: TextStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
    valueTextStyle: TextStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.Black),
    labelTextStyle: TextStyle = TextStyle(fontSize = 12.sp, color = Color.Gray)
) {
    val clickableMod = if (item.onClick != null) {
        Modifier.clickable { item.onClick.invoke() }
    } else Modifier

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(clickableMod)
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon trái
        item.leadingIcon?.let {
            Image(painter = it, contentDescription = null)
            Spacer(Modifier.width(12.dp))
        }

        // Nội dung
        Column(Modifier.weight(1f)) {
            if (item.value != null) {
                Text(text = item.title, style = labelTextStyle)
                Spacer(Modifier.height(4.dp))
                Text(text = item.value, style = valueTextStyle)
            } else {
                Text(text = item.title, style = titleTextStyle)
            }
        }

        // Icon phải
        item.trailingIcon?.let {
            Spacer(Modifier.width(12.dp))
            Image(painter = it, contentDescription = null)
        }
    }

    if (showDividerBelow) {
        Divider(color = dividerColor, thickness = 1.dp)
    }
}

@Composable
fun InfoListCard(
    items: List<InfoListItem>,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    borderColor: Color = Color(0x0A000000),
    titleTextStyle: TextStyle = TextStyle(fontSize = 16.sp, color = Color.Black),
    valueTextStyle: TextStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.Black),
    labelTextStyle: TextStyle = TextStyle(fontSize = 12.sp, color = Color.Gray)
) {
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = borderColor, shape = shape)
    ) {
        items.forEachIndexed { index, item ->
            InfoListItemRow(
                item = item,
                showDividerBelow = index != items.lastIndex,
                titleTextStyle = titleTextStyle,
                valueTextStyle = valueTextStyle,
                labelTextStyle = labelTextStyle
            )
        }
    }
}
