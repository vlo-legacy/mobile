package com.f19.designsystem.components.switch

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CustomIOSSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    var isChecked by remember { mutableStateOf(checked) }
    
    // Cập nhật isChecked khi prop checked thay đổi
    LaunchedEffect(checked) {
        isChecked = checked
    }

    Box(
        modifier = Modifier
            .size(33.dp, 19.dp) // Giữ nguyên kích thước 33x20 dp như yêu cầu
            .background(
                color = if (isChecked) Color(0xFF24A85D) else Color(0xFFD1D1D6), // Màu xanh iOS khi bật, xám khi tắt
                shape = RoundedCornerShape(10.dp) // Bo góc 50% của chiều cao 20 dp
            )
            .border(
                width = 0.5.dp,
                color = Color(0xFF8E8E93), // Viền nhẹ như iOS
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { isChecked = !isChecked; onCheckedChange(isChecked) }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .offset(x = if (isChecked) 13.dp else 0.dp)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp)
                )
                .border(
                    width = 0.5.dp,
                    color = Color(0xFF8E8E93),
                    shape = RoundedCornerShape(8.dp)
                )
        )
    }
}