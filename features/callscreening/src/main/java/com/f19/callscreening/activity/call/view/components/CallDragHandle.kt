package com.f19.callscreening.activity.call.view.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.input.pointer.consume
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.f19.resource.R


//@Composable
//fun CallSwipeButtons(
//    onAccept: () -> Unit,
//    onDecline: () -> Unit
//) {
//    val maxOffset = 250f
//    val leftOffset = remember { Animatable(0f) }
//    val rightOffset = remember { Animatable(0f) }
//
//    Box(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(150.dp)
//            .padding(horizontal = 24.dp),
//        contentAlignment = Alignment.Center
//    ) {
//        Box(
//            modifier = Modifier
//                .align(Alignment.CenterStart)
//        ) {
//            SwipeButton(
//                icon = Icons.Default.Call,
//                tint = Color.Green,
//                offset = leftOffset,
//                maxOffset = maxOffset,
//                onSwiped = onAccept
//            )
//        }
//
//        // Nút Decline nằm bên phải
//        Box(
//            modifier = Modifier
//                .align(Alignment.CenterEnd)
//        ) {
//            SwipeButton(
//                icon = Icons.Default.CallEnd,
//                tint = Color.Red,
//                offset = rightOffset,
//                maxOffset = -maxOffset,
//                onSwiped = onDecline
//            )
//        }
//    }
//}
//
//@Composable
//fun SwipeButton(
//    icon: ImageVector,
//    tint: Color,
//    offset: Animatable<Float, AnimationVector1D>,
//    maxOffset: Float,
//    onSwiped: () -> Unit
//) {
//    val scope = rememberCoroutineScope()
//
//    Box(
//        modifier = Modifier
//            .offset { IntOffset(offset.value.roundToInt(), 0) }
//            .size(60.dp)
//            .background(Color.White, CircleShape)
//            .clip(CircleShape)
//            .pointerInput(Unit) {
//                detectDragGestures(
//                    onDragEnd = {
//                        if (abs(offset.value) > abs(maxOffset * 0.7)) {
//                            onSwiped()
//                        } else {
//                            scope.launch { offset.animateTo(0f) }
//                        }
//                    },
//                    onDrag = { change, dragAmount ->
//                        change.consume()
//                        val newOffset = (offset.value + dragAmount.x).coerceIn(
//                            if (maxOffset > 0) 0f else maxOffset,
//                            if (maxOffset > 0) maxOffset else 0f
//                        )
//                        scope.launch {
//                            offset.snapTo(newOffset)
//                        }
//                    }
//                )
//            },
//        contentAlignment = Alignment.Center
//    ) {
//        Icon(
//            imageVector = icon,
//            contentDescription = null,
//            tint = tint,
//            modifier = Modifier.size(32.dp)
//        )
//    }
//}

@Composable
fun CallDragHandle(
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val offsetX = remember { Animatable(0f) }
    val triggerDistance = 180f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        contentAlignment = Alignment.Center
    ) {
        RippleBackground(offsetX.value)

        DraggableCenterButton(
            offsetX = offsetX,
            onSwiped = { direction ->
                if (direction > 0) onAccept()
                else onDecline()
            },
            triggerDistance = triggerDistance
        )

        Icon(
            imageVector = Icons.Default.CallEnd,
            contentDescription = "Decline",
            tint = Color.Red.copy(alpha = (-offsetX.value / triggerDistance).coerceIn(0f, 1f)),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 32.dp)
        )

        Icon(
            imageVector = Icons.Default.Call,
            contentDescription = "Accept",
            tint = Color.Green.copy(alpha = (offsetX.value / triggerDistance).coerceIn(0f, 1f)),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 32.dp)
        )
    }
}


@Composable
fun DraggableCenterButton(
    offsetX: Animatable<Float, AnimationVector1D>,
    onSwiped: (Float) -> Unit,
    triggerDistance: Float
) {
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.value.roundToInt(), 0) }
            .size(80.dp)
            .background(Color.White, CircleShape)
            .clip(CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        when {
                            offsetX.value > triggerDistance -> onSwiped(1f)
                            offsetX.value < -triggerDistance -> onSwiped(-1f)
                            else -> scope.launch {
                                offsetX.animateTo(0f)
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount.x)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_swap),
            contentDescription = null,
            tint = Color.Green,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun RippleBackground(offsetX: Float) {
    val radius = (abs(offsetX) * 1.5f).coerceAtMost(300f)

    Box(
        modifier = Modifier
            .size((radius * 2).dp)
            .background(Color.Gray.copy(alpha = 0.2f), CircleShape)
    )
}
