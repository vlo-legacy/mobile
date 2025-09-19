package com.f19.designsystem.extensions

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.f19.designsystem.components.rememberState

fun Modifier.square(size: Dp): Modifier = composed {
    return@composed this.then(
        Modifier
            .height(size)
            .width(size)
    )
}

fun Modifier.shimmerBackground(shape: Shape = RectangleShape, label: String = "label"): Modifier =
    composed {
        val transition = rememberInfiniteTransition(label = label)

        val translateAnimation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 400f,
            animationSpec = infiniteRepeatable(
                tween(durationMillis = 1500, easing = LinearOutSlowInEasing),
                RepeatMode.Restart
            ),
            label = label,
        )
        val shimmerColors = listOf(
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.4f),
        )
        val brush = Brush.linearGradient(
            colors = shimmerColors,
            start = Offset(translateAnimation, translateAnimation),
            end = Offset(translateAnimation + 100f, translateAnimation + 100f),
            tileMode = TileMode.Mirror,
        )
        return@composed this.then(Modifier.background(brush, shape))
    }

fun Modifier.noRippleClickable(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    this.clickable(
        enabled = enabled,
        indication = null,
        interactionSource = remember { MutableInteractionSource() },
        onClick = onClick
    )
}

fun Modifier.consumeTaps(): Modifier = composed {
    this.clickable(
        indication = null,
        interactionSource = remember { MutableInteractionSource() }
    ) {}
}

fun Modifier.outsideClickHideKeyboard(): Modifier = composed {
    val keyboardController = LocalSoftwareKeyboardController.current
    this.pointerInput(Unit) {
        detectTapGestures(
            onTap = {
                keyboardController?.hide()
            }
        )
    }
}

fun Modifier.shimmerEffect(
    shape: Shape = RectangleShape,
    shimmerBaseColor: Color = Color(0xFFEDEDED),
    shimmerHighlightColor: Color = Color(0xFFF7F7F7)
): Modifier =
    composed {
        val size = rememberState { IntSize.Zero }
        val transition = rememberInfiniteTransition(label = "ShimmerEffectTransition")
        val startOffsetX = transition.animateFloat(
            initialValue = -2 * size.value.width.toFloat(),
            targetValue = 2 * size.value.width.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1000)
            ),
            label = "ShimmerEffectTransition"
        )

        background(
            brush = Brush.linearGradient(
                colors = listOf(
                    shimmerBaseColor,
                    shimmerHighlightColor,
                    shimmerBaseColor,
                ),
                start = Offset(startOffsetX.value, 0f),
                end = Offset(
                    startOffsetX.value + size.value.width.toFloat(),
                    size.value.height.toFloat()
                )
            ),
            shape = shape
        )
            .onGloballyPositioned {
                size.value = it.size
            }
    }