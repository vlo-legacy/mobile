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
import kotlinx.coroutines.delay

@Composable
fun LoadingRingAnimation(
    modifier: Modifier = Modifier,
    indicatorSize: Dp = 48.dp,
    strokeWidth: Dp = 3.dp,
    color: Color = Color(0xFF24A85D),
    isLoading: Boolean = true,
    content: @Composable () -> Unit
) {
    var showAnimation by remember { mutableStateOf(isLoading) }

    LaunchedEffect(isLoading) {
        if (isLoading) {
            showAnimation = true
        } else {
            delay(2000)
            showAnimation = false
        }
    }

    if (!showAnimation) {
        Box(
            modifier = modifier.size(indicatorSize),
            contentAlignment = Alignment.TopCenter
        ) {
            content()
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ring")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle_anim"
    )

    Box(
        modifier = modifier.size(indicatorSize),
        contentAlignment = Alignment.TopCenter
    ) {
        content()

        Canvas(
            modifier = Modifier
                .size(indicatorSize)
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
                            startAngle = 0f,
                            sweepAngle = 90f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            topLeft = topLeft,
                            size = arcSz
                        )
                    }
                }
        ) { /* no-op */ }
    }
}