package com.f19.designsystem.components.ripplingIcon

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import androidx.compose.runtime.State

@Composable
fun RipplingIcon(
    modifier: Modifier = Modifier,
    icon: Painter,
    iconSize: Dp = 108.dp,
    circleColor: Color = Color.White,
    maxRadius: Dp = 100.dp,
    rippleCount: Int = 3,
    durationMillis: Int = 3000,
    delayBetweenRipples: Int = 1000,
    enableRipples: Boolean = true
) {
    val ripples: List<State<Float>> = if (enableRipples) {
        val infiniteTransition = rememberInfiniteTransition()
        List(rippleCount) { index ->
            infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = durationMillis, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                    initialStartOffset = StartOffset(index * delayBetweenRipples)
                )
            )
        }
    } else emptyList()

    Box(
        modifier = modifier.size(maxRadius * 2),
        contentAlignment = Alignment.Center
    ) {
        if (enableRipples) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val maxR = maxRadius.toPx()
                val startR = iconSize.toPx() / 2f

                ripples.forEach { animState ->
                    val fraction = animState.value
                    val radius = lerp(startR, maxR, fraction)
                    val alpha = (1f - fraction).coerceIn(0f, 1f)
                    drawCircle(
                        color = circleColor.copy(alpha = alpha),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

//        Icon(
//            painter = icon,
//            contentDescription = null,
//            tint = Color.White,
//            modifier = Modifier.size(iconSize)
//        )

        Image(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(iconSize)
        )
    }
}
