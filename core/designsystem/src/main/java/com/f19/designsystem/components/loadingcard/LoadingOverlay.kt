package com.f19.designsystem.components.loadingcard

import SimpleCardLoading
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun LoadingOverlay(isLoading: Boolean,title: String, content: @Composable () -> Unit) {
    Box {
        content()
        if (isLoading) {
            // Overlay mờ và loading nằm giữa màn
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.24f))
                    .noRippleClickable {}, // Không cho thao tác
                contentAlignment = Alignment.Center
            ) {
                SimpleCardLoading(title = title)
            }
        }
    }
}

// Extension nhỏ để block thao tác luôn
fun Modifier.noRippleClickable(onClick: () -> Unit = {}) = this.then(
    Modifier.pointerInput(Unit) { /* block click */ }
)