package com.f19.phone.ui.view.component.favorite_contacts

import android.content.Context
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
import androidx.compose.ui.res.stringResource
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.DpOffset
import com.f19.common.utils.formatPhoneToE164
import com.f19.model.response.SendOtpResponse
//import com.f19.common.extensions.toNationalPhoneNumber
import kotlin.math.abs

// Bảng màu chủ đạo xanh lá cây và trắng với các tông màu đẹp
private val avatarColors = listOf(
    Color(0xFF22C55E), // Green - A
    Color(0xFF16A34A), // Green 600 - B  
    Color(0xFF15803D), // Green 700 - C
    Color(0xFF166534), // Green 800 - D
    Color(0xFF14532D), // Green 900 - E
    Color(0xFF4ADE80), // Green 400 - F
    Color(0xFF65A30D), // Lime 600 - G
    Color(0xFF84CC16), // Lime 500 - H
    Color(0xFFA3E635), // Lime 400 - I
    Color(0xFFBEF264), // Lime 300 - J
    Color(0xFFD9F99D), // Lime 200 - K
    Color(0xFFECFCCB), // Lime 100 - L
    Color(0xFFF7FEE7), // Lime 50 - M
    Color(0xFFF0FDF4), // Green 50 - N
    Color(0xFFDCFCE7), // Green 100 - O
    Color(0xFFBBF7D0), // Green 200 - P
    Color(0xFF86EFAC), // Green 300 - Q
    Color(0xFF6EE7B7), // Emerald 300 - R
    Color(0xFF34D399), // Emerald 400 - S
    Color(0xFF10B981), // Emerald 500 - T
    Color(0xFF059669), // Emerald 600 - U
    Color(0xFF047857), // Emerald 700 - V
    Color(0xFF065F46), // Emerald 800 - W
    Color(0xFF064E3B), // Emerald 900 - X
    Color(0xFF0F766E), // Teal 600 - Y
    Color(0xFF115E59)  // Teal 700 - Z
)

/**
 * Tạo màu sắc dựa trên chữ cái đầu tiên của tên
 * Sử dụng hash code để đảm bảo cùng một chữ cái luôn cho cùng một màu
 */
private fun getAvatarColor(name: String): Color {
    if (name.isEmpty()) return avatarColors[0]
    
    val firstChar = name.first().uppercaseChar()
    val colorIndex = abs(firstChar.code - 'A'.code) % avatarColors.size
    return avatarColors[colorIndex]
}

/**
 * Lấy chữ cái đầu tiên của tên
 */
private fun getInitial(itemData: ItemData,context: Context): String {
    if (itemData.title.isEmpty()) return context.formatPhoneToE164(itemData.phoneNum).first().toString()
    return itemData.title.first().uppercaseChar().toString()
}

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
    val context = LocalContext.current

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
                    .aspectRatio(1f)
                    .clip(CircleShape)
            ) {
                if(item.photoUri.isEmpty() && item.title.isNotEmpty()){
                    val backgroundColor = remember(item.title) { getAvatarColor(item.title) }
                    val initial = remember(item) { getInitial(item,context) }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(backgroundColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = TextStyle(
                                fontSize = with(LocalDensity.current) { (90.dp.toPx() / 2.5f).toSp() },
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            ),
                            maxLines = 1
                        )
                    }
                }else if(item.photoUri.isNotEmpty()){
                    AsyncImage(
                        model = item.photoUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }else{
                    Icon(
                        painter = painterResource(R.drawable.avatar_placeholder),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }
            Spacer(modifier= Modifier.size(8.dp))
            Text(
                text = item.title.ifEmpty { item.phoneNum },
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
                modifier= Modifier.background(color = Color.White)
            ) {
                Column (modifier = Modifier.fillMaxHeight()){
                    Text(
                        text = item.phoneNum,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color.Black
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
                        text = stringResource(com.f19.l10n.R.string.draggableContactItem_contextMenu_message),
                        onClick = { onMessage(); showContextMenu = false }
                    )
                    ContextMenuItem(
                        icon = R.drawable.ic_view_profile,
                        text = stringResource(com.f19.l10n.R.string.draggableContactItem_contextMenu_viewProfile),
                        onClick = { onViewProfile(); showContextMenu = false }
                    )
                    ContextMenuItem(
                        icon = R.drawable.call,
                        text = stringResource(com.f19.l10n.R.string.draggableContactItem_contextMenu_call),
                        onClick = { onCall(); showContextMenu = false }
                    )
                    ContextMenuItem(
                        icon = R.drawable.ic_remove,
                        text = stringResource(com.f19.l10n.R.string.draggableContactItem_contextMenu_remove),
                        textColor = Color.Black,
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
    textColor: Color = Color.Black,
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
