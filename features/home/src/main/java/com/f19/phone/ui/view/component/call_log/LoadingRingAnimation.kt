package com.f19.phone.ui.view.component.call_log

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LoadingRingAnimation(
    modifier: Modifier = Modifier,
    indicatorSize: Dp = 48.dp,           // 👈 đổi tên tránh trùng với DrawScope.size
    strokeWidth: Dp = 3.dp,
    color: Color = Color(0xFF24A85D),
    isLoading: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.size(indicatorSize),
        contentAlignment = Alignment.Center
    ) {
        // Nội dung chính (avatar/ảnh/icon)
        content()

        if (!isLoading) return@Box

        // Chỉ tạo animation khi cần
        val angle by rememberInfiniteTransition(label = "ring")
            .animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = LinearEasing)
                ),
                label = "angle_anim"
            )

        Canvas(
            modifier = Modifier
                .size(indicatorSize)
                // Quay layer, phần hình học được cache → mượt hơn
                .graphicsLayer { rotationZ = angle }
                .drawWithCache {
                    val strokePx = strokeWidth.toPx()
                    val d = minOf(size.width, size.height)
                    val r = (d - strokePx) / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val topLeft = center - Offset(r, r)
                    val arcSz = androidx.compose.ui.geometry.Size(r * 2, r * 2)
                    onDrawBehind {
                        drawArc(
                            color = color,
                            startAngle = 0f,          // quay bằng layer nên startAngle = 0
                            sweepAngle = 90f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            topLeft = topLeft,
                            size = arcSz
                        )
                    }
                }
        ) { /* no-op, vẽ trong cache */ }
    }
}
