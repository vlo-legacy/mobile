package com.f19.chat.message.view.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.resource.R
import fzPoppins

@Composable
fun DateSeparator(date: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = Color(0xFFE3E3E3), 
                    shape = RoundedCornerShape(size = 100.dp)
                )
                .padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = date, 
                style = TextStyle(
                    fontSize = 10.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF606060),
                )
            )
        }
    }
}


@Composable
fun MessageDropdownMenuItems(
    onItemClick: () -> Unit,
    onBlockNumber: () -> Unit = {},
    onUnblockNumber: () -> Unit = {},
    onViewProfile: () -> Unit = {},
    onAddContact: () -> Unit = {},
    onDeleteConvention: () -> Unit = {},
    isNumberBlocked: Boolean = false
) {
    val menuItems = listOf(
        Triple("Thêm liên hệ", R.drawable.ic_add_account, onAddContact),
        Triple("Xem hồ sơ", R.drawable.ic_view_profile, onViewProfile),
        Triple("Xóa tin nhắn", R.drawable.ic_remove_2, onDeleteConvention),
        Triple(
            if (isNumberBlocked) "Bỏ chặn số này" else "Chặn số này", 
            R.drawable.ic_spam, 
            if (isNumberBlocked) onUnblockNumber else onBlockNumber
        ),
    )

    menuItems.forEach { (title, icon, action) ->
        DropdownMenuItem(text = {
            Text(
                text = title, 
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF333333)
                )
            )
        }, leadingIcon = {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = title,
                modifier = Modifier.size(16.dp),
                tint = Color(0xFF333333)
            )
        }, onClick = {
            when (title) {
                "Chặn số này" -> onBlockNumber()
                "Bỏ chặn số này" -> onUnblockNumber()
                "Thêm liên hệ" -> onAddContact()
                "Xem hồ sơ" -> onViewProfile()
                "Xóa tin nhắn" -> onDeleteConvention()
                else -> onItemClick()
            }
        })
    }
}

@Composable
fun SelectionActionItem(
    icon: Int, 
    label: String, 
    modifier: Modifier = Modifier, 
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable { onClick() }
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            tint = Color(0xFF333333),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label, 
            style = TextStyle(
                fontSize = 10.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF333333)
            )
        )
    }
}

@Composable
fun MessageDefaultSmsWarning(
    context: android.content.Context,
    smsRoleLauncher: androidx.activity.result.ActivityResultLauncher<android.content.Intent>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3CD)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_bell),
                    contentDescription = "Warning",
                    tint = Color(0xFF856404),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Để gửi và nhận tin nhắn, hãy đặt làm SMS mặc định",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF856404)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            
            TextButton(
                onClick = {
                    com.f19.common.utils.requestDefaultSmsRole(context, smsRoleLauncher) { granted ->
                        // Handle result
                    }
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF24A85D)
                )
            ) {
                Text(
                    text = "Cài đặt",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500)
                    )
                )
            }
        }
    }
} 