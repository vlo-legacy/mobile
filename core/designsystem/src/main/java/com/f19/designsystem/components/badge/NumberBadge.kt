package com.f19.designsystem.components.badge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins

@Composable
fun NumberBadge(
    number: Int,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFF6FCF97), // mặc định màu xanh lá
    contentColor: Color = Color.White,          // chữ trắng
    fontSize: TextUnit = 12.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    size: Dp = 24.dp,                           // đường kính hình tròn
    shape: Shape = CircleShape                  // hoặc RoundedCornerShape
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .background(color = backgroundColor, shape = shape)
    ) {
        Text(
            text = number.toString(),
            color = contentColor,
            fontSize = fontSize,
            fontWeight = fontWeight,
            fontFamily = fzPoppins
        )
    }
}