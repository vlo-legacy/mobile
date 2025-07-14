package com.f19.designsystem.components.textfield

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins
import kotlinx.coroutines.delay
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.res.painterResource
import com.f19.resource.R

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimatedSearchField(
    searchQuery: String,
    placeholders: List<String> = listOf(
        "Tìm kiếm số điện thoại",
        "Tìm kiếm mã số thuế",
        "Tìm kiếm mã số thuế doanh nghiệp",
        "Tìm kiếm tin nhắn",
        "Tìm kiếm STK",
        "Tìm kiếm số Hotline",
    ),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // state để chọn placeholder
    var currentIdx by remember { mutableStateOf(0) }

    // vòng lặp thay đổi placeholder mỗi 3s
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            currentIdx = (currentIdx + 1).rem(placeholders.size)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 15.dp)
    ){
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { /* readOnly: bỏ trống */ },
            readOnly = true,
            singleLine = true,

            modifier = Modifier
                .matchParentSize(),

            placeholder = {
                // AnimatedContent tự động animate khi targetState thay đổi
                AnimatedContent(
                    targetState = placeholders[currentIdx],
                    transitionSpec = {
                        // trượt vào từ trên, trượt ra xuống
                        slideInVertically { fullHeight -> -fullHeight } + fadeIn() with
                                slideOutVertically { fullHeight -> fullHeight } + fadeOut()
                    }
                ) { text ->
                    Text(
                        text = text,
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFFA1A1A1)
                        )
                    )
                }
            },

            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            },

            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF24A85D),
                unfocusedBorderColor = Color(0x0A000000)
            )
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    // disable ripple highlight nếu muốn: indication = null
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    onClick()
                }
        )
    }
}
