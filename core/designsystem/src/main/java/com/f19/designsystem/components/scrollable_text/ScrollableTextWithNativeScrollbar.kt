package com.f19.designsystem.components.scrollable_text

import android.util.TypedValue
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.sp

@Composable
fun ScrollableTextWithNativeScrollbar(
    modifier: Modifier = Modifier,
    text: String,
    textColor: Color = Color.Black,
    textSizeSp: Float = 14f,
    containerHeight: Dp = 200.dp
) {
    val context = LocalContext.current
    AndroidView(
        modifier = modifier
            .then(Modifier)
            .height(containerHeight)
            .fillMaxWidth(),
        factory = { ctx ->
            // Create ScrollView with scrollbar
            ScrollView(ctx).apply {
                // enable always visible scrollbar
                isVerticalScrollBarEnabled = true
                scrollBarFadeDuration = 0
                scrollBarDefaultDelayBeforeFade = 0
                // set scrollbar width
                setScrollBarSize(8)
                // Add a TextView child
                addView(TextView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    setText(text, TextView.BufferType.NORMAL)
                    setTextColor(textColor.toArgb())
                    setLineSpacing(0f, 1.3f)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp)
                })
            }
        }
    )
}