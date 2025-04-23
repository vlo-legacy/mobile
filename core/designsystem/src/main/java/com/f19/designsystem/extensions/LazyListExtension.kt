package com.f19.designsystem.extensions

import androidx.compose.foundation.lazy.LazyListState

suspend fun LazyListState.scrollToTop(){
    animateScrollToItem(0)
}