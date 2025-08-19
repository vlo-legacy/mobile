package com.f19.chat.message.view.widget

import android.provider.Telephony
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.f19.chat.message.data.Message
import com.f19.common.utils.UIConstants
import com.f19.common.utils.createClickableText
import com.f19.common.utils.formatTimestamp
import com.f19.resource.R
import fzPoppins
import java.util.regex.Pattern

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageItem(
    message: Message,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onRetryMessage: (String) -> Unit = {},
    onSetMessageToResend: (String) -> Unit = {},
    onLinkClick: (String) -> Unit = {}
) {
    var isAnimating by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Animation states
    val animationProgress by animateFloatAsState(
        targetValue = if (isAnimating || selectionMode) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        finishedListener = {
            if (isAnimating && it == 1f) {
                onLongClick()
                isAnimating = false
            }
        })

    // Khác biệt cho tin nhắn gửi và nhận
    val messageOffset = if (message.isSent) {
        (-25 * animationProgress).dp
    } else {
        0.dp
    }

    val messageWidthFraction = 0.64f
    val iconAlpha = animationProgress

    // Reset animation khi chế độ chọn bị tắt
    LaunchedEffect(selectionMode) {
        if (!selectionMode) {
            isAnimating = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (selectionMode && isSelected) UIConstants.colorSelected else Color.Transparent
            )
            .padding(vertical = 4.dp, horizontal = 16.dp)
            .then(
                if (selectionMode) {
                    // Chỉ cho phép click khi ở chế độ selection
                    Modifier.clickable { onClick() }
                } else {
                    // Ở chế độ thường, chỉ cho phép long press
                    Modifier
                }
            )
            .then(
                if (!selectionMode) {
                    // Chỉ cho phép long press khi KHÔNG ở chế độ selection
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                if (!isAnimating) {
                                    isAnimating = true
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        // Check if message contains Google Maps location link
        val locationData = extractLocationFromGoogleMapsLink(message.text)
        val backgroundColor = if (locationData != null || (message.isMMS && message.attachment != null)) {
            Color.Transparent // No background for location and MMS messages
        } else {
            if (message.isSent) Color(0xFFDCF8C6) else Color(0xFFF4F4F4)
        }

        val bubbleShape = if (message.isSent) {
            RoundedCornerShape(
                topStart = 20.dp, topEnd = 0.dp, bottomEnd = 20.dp, bottomStart = 20.dp
            )
        } else {
            RoundedCornerShape(
                topStart = 0.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (message.isSent) {
                        Modifier.offset(x = messageOffset)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (message.isSent && (selectionMode || isAnimating)) {
                        Modifier.padding(end = 4.dp)
                    } else {
                        Modifier
                    }
                ),
            horizontalAlignment = if (message.isSent) Alignment.End else Alignment.Start
        ) {
            Row(
                modifier = if (message.isMMS && message.attachment != null) {
                    Modifier.wrapContentSize()
                } else {
                    Modifier.fillMaxWidth()
                },
                horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .then(
                            if (message.isSent) {
                                Modifier.widthIn(max = 250.dp)
                            } else if (message.isMMS && message.attachment != null) {
                                Modifier.wrapContentSize()
                            } else {
                                Modifier.fillMaxWidth(messageWidthFraction)
                            }
                        )
                        .then(
                            if (locationData != null || (message.isMMS && message.attachment != null)) {
                                // Add border with same color as sent message for location and MMS messages
                                Modifier.border(
                                    width = 2.dp,
                                    color = Color(0xFFDCF8C6),
                                    shape = bubbleShape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .background(
                            color = backgroundColor, 
                            shape = bubbleShape
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        // Check if message contains Google Maps location link
                        val locationData = extractLocationFromGoogleMapsLink(message.text)
                        
                        if (locationData != null) {
                            // Show both link and LocationPreview for Google Maps links
                            Column {
                                // Show the Google Maps link
                                ClickableText(
                                    text = createClickableText(message.text) { url ->
                                        onLinkClick(url)
                                    },
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontFamily = fzPoppins,
                                        color = Color(0xFF1976D2), // Blue color for link
                                        textDecoration = TextDecoration.Underline
                                    ),
                                    onClick = { offset ->
                                        val annotatedString = createClickableText(message.text) { }
                                        annotatedString.getStringAnnotations("url", offset, offset).firstOrNull()?.let { annotation ->
                                            onLinkClick(annotation.item)
                                        }
                                    }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                // Show LocationPreview
                                LocationPreview(
                                    latitude = locationData.first,
                                    longitude = locationData.second,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            // Show MMS as card preview (like LocationPreview)
                            if (message.isMMS && message.attachment != null) {
                                MmsPreview(
                                    attachment = message.attachment,
                                    modifier = Modifier.wrapContentSize()
                                )
                            } else {
                                // Show normal text for SMS messages
                                ClickableText(
                                    text = createClickableText(message.text) { url ->
                                        onLinkClick(url)
                                    },
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        fontFamily = fzPoppins,
                                        color = if (message.isRead) Color.Black else Color.Gray
                                    ),
                                    onClick = { offset ->
                                        val annotatedString = createClickableText(message.text) { }
                                        annotatedString.getStringAnnotations("url", offset, offset).firstOrNull()?.let { annotation ->
                                            onLinkClick(annotation.item)
                                        }
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = when (message.simSlot) {
                                        1 -> R.drawable.ic_simcard_1
                                        2 -> R.drawable.ic_simcard_2
                                        else -> R.drawable.ic_simcard_1
                                    }
                                ),
                                contentDescription = "SIM ${message.simSlot}",
                                tint = Color(0xFF9E9E9E),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = formatTimestamp(message.timestamp),
                                fontSize = 12.sp,
                                fontFamily = fzPoppins,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
                            
            // Hiển thị trạng thái tin nhắn bên dưới với khoảng cách 4dp
            if (message.isSent) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start
                ) {
                    when (message.type) {
                        Telephony.Sms.MESSAGE_TYPE_OUTBOX -> {
                            Text(
                                text = "Đang gửi...",
                                fontSize = 12.sp,
                                fontFamily = fzPoppins,
                                color = Color(0xFF2196F3),
                                fontWeight = FontWeight(500)
                            )
                        }
                        Telephony.Sms.MESSAGE_TYPE_FAILED -> {
                            Text(
                                text = "Chưa được gửi",
                                fontSize = 10.sp,
                                fontFamily = fzPoppins,
                                color = Color(0xFFE53E3E),
                                fontWeight = FontWeight(500),
                                modifier = Modifier.clickable {
                                    onSetMessageToResend(message.id)
                                    onRetryMessage(message.text)
                                }
                            )
                        }
                        Telephony.Sms.MESSAGE_TYPE_SENT -> {
                            // Đã gửi thành công - không hiển thị gì thêm
                        }
                    }
                }
            }
        }

        // Biểu tượng chọn ở vị trí cố định cho cả 2 loại tin nhắn
        if (selectionMode || isAnimating) {
            Image(
                painter = painterResource(id = if (isSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                contentDescription = if (isSelected) "Đã chọn" else "Chưa chọn",
                modifier = Modifier
                    .size(17.dp)
                    .alpha(iconAlpha)
                    .align(Alignment.CenterEnd)
                    .clickable { onClick() }
            )
        }
    }
} 

// Function to extract latitude and longitude from Google Maps link
private fun extractLocationFromGoogleMapsLink(text: String): Pair<Double, Double>? {
    // Pattern for Google Maps links like: https://www.google.com/maps?q=37.4219983,-122.084
    val pattern = Pattern.compile("https://www\\.google\\.com/maps\\?q=([\\d.-]+),([\\d.-]+)")
    val matcher = pattern.matcher(text)
    
    if (matcher.find()) {
        try {
            val latitude = matcher.group(1)?.toDouble()
            val longitude = matcher.group(2)?.toDouble()
            
            if (latitude != null && longitude != null) {
                return Pair(latitude, longitude)
            }
        } catch (e: NumberFormatException) {
            // Invalid coordinates
        }
    }
    
    return null
} 