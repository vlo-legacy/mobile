package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.f19.call.model.contacts.Contact
import com.f19.resource.R
import fzPoppins
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRowDefaults.Divider
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.DpOffset

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraggableContactItem(
    item: ItemData,
    modifier: Modifier,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onMessage: () -> Unit = {},
    onViewProfile: () -> Unit = {},
    onCall: () -> Unit = {},
    onRemove: () -> Unit = {}
) {
    var showContextMenu by remember { mutableStateOf(false) }
    var itemPosition by remember { mutableStateOf(0f to 0f) }
    var itemHeight by remember { mutableStateOf(0f) }
    val density = LocalDensity.current

    Box {
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                .onGloballyPositioned { coordinates ->
                    val position = coordinates.positionInParent()
                    itemPosition = position.x to position.y
                    itemHeight = coordinates.size.height.toFloat()
                }
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        showContextMenu = true
                        onLongClick()
                    }
                )
        ){
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, shape = CircleShape)
                    .clip(CircleShape)
            ) {
                if(item.photoUri.isEmpty()){
                    Image(
                        painter = painterResource(id = R.drawable.ic_person),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
//                        colorFilter = ColorFilter.tint(Color.Gray)
                    )
                }else{
                    AsyncImage(
                        model = item.photoUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
            Spacer(modifier= Modifier.size(8.dp))
            Text(
                text = item.title,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xff374151),
                )
            )

            DropdownMenu(
                expanded = showContextMenu,
                onDismissRequest = { showContextMenu = false },
                modifier= Modifier.background(color = Color(0xFF2D2D2D))
            ) {
                Column (modifier = Modifier.fillMaxHeight()){
                    Text(
                        text = item.phoneNum,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    Divider(
                        color = Color(0xFF404040),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    ContextMenuItem(
                        icon = R.drawable.ic_messages,
                        text = "Tin nhắn",
                        onClick = { onMessage(); showContextMenu = false }
                    )
                    ContextMenuItem(
                        icon = R.drawable.ic_view_profile,
                        text = "Xem Hồ Sơ",
                        onClick = { onViewProfile(); showContextMenu = false }
                    )
                    ContextMenuItem(
                        icon = R.drawable.call,
                        text = "Gọi",
                        onClick = { onCall(); showContextMenu = false }
                    )
                    ContextMenuItem(
                        icon = R.drawable.ic_remove,
                        text = "Loại bỏ",
                        textColor = Color(0xFFFF6B6B),
                        onClick = { onRemove(); showContextMenu = false }
                    )
                }
            }
        }

    }
}

@Composable
private fun ContextMenuItem(
    icon: Int,
    text: String,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = text,
            modifier = Modifier.size(20.dp),
            tint = textColor
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = text,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = textColor
            )
        )
    }
}
