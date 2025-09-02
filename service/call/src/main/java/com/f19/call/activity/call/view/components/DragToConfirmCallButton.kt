package com.f19.call.activity.call.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fzPoppins
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun DragToConfirmCallButton(
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    whiteRingRadiusDp: Float = 180f,
    whiteRingStrokeDp: Float = 1f,
    painterResource:Int,
    title:String
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    // Kích thước container để tính tâm & clipping tự nhiên (Canvas sẽ cắt phần dư ra ngoài)
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    // Trạng thái kéo
    var isDragging by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var reachedHaptic by remember { mutableStateOf(false) } // tránh rung nhiều lần

    // px
    val whiteRingRadiusPx = with(density) { whiteRingRadiusDp.dp.toPx() }
    val whiteRingStrokePx = with(density) { whiteRingStrokeDp.dp.toPx() }

    // Ngưỡng để coi là FULL (từ tâm -> mép trong của vòng trắng)
    val fullRadiusPx =(whiteRingRadiusPx - whiteRingStrokePx * 0.5f).coerceAtLeast(1f)

    Box(
        modifier
            .fillMaxWidth()
            .height(320.dp)
            .onSizeChanged { boxSize = it }
            .pointerInput(boxSize, whiteRingRadiusPx) {
                detectDragGestures(
                    onDragStart = { isDragging = true },
                    onDrag = { change, _ ->
                        // Sử dụng logic center mới thay vì center() function cũ
                        val centerX = boxSize.width / 2f
                        val centerY = boxSize.height / 2f
                        val c = Offset(centerX, centerY)
                        
                        val d = hypot(
                            (change.position.x - c.x).toDouble(),
                            (change.position.y - c.y).toDouble()
                        ).toFloat()
                        progress = (d / fullRadiusPx).coerceIn(0f, 1f)

                        if (progress >= 1f && !reachedHaptic) {
                            // rung 1 lần khi đầy
                            reachedHaptic = true
                            // HapticFeedbackType.LongPress làm việc ổn ở màn hình khóa
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        }
                    },
                    onDragEnd = {
                        if (progress >= 1f) onConfirmed()
                        // reset
                        isDragging = false
                        progress = 0f
                        reachedHaptic = false
                    },
                    onDragCancel = {
                        isDragging = false
                        progress = 0f
                        reachedHaptic = false
                    }
                )
            }
    ) {
        // Lớp vẽ vòng tròn trắng + vùng xám nở dần
        Canvas(Modifier.matchParentSize()) {
            // Vẽ giữa Column mới thay vì sử dụng center() function cũ
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val c = Offset(centerX, centerY)

            // Chỉ hiện vòng trắng khi đang kéo hoặc có progress
            if (isDragging || progress > 0f) {
                // Vòng trắng (bị Canvas cắt tự nhiên theo biên màn hình/container)
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = whiteRingRadiusPx,
                    center = c,
                )
            }

            // Vùng xám đen nở dần (từ center -> chạm mép trong vòng trắng)
            if (isDragging || progress > 0f) {
                val innerRadius = (fullRadiusPx * progress)
                if (innerRadius > 0f) {
                    drawCircle(
                        color = Color(0xAA000000), // xám đen
                        radius = innerRadius,
                        center = c
                    )
                }
            }
        }

        // Nút đỏ ở tâm (không di chuyển; "kích hoạt" khi progress full)
        val knobSize = 70.dp
        
        // Column chứa icon và text, đặt ở vị trí center
        Column(
            modifier = Modifier
                .fillMaxSize()
                .wrapContentSize(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon ở trên
            Box(
                modifier = Modifier
                    .size(knobSize)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(painterResource),
                    tint = Color.Unspecified,
                    contentDescription = "End/Confirm",
                )
            }
            Spacer(modifier= Modifier.size(15.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xCCFFFFFF),
                ),
                maxLines = 1
            )
        }
    }
}