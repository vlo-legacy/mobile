package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import sh.calvin.reorderable.rememberReorderableLazyGridState
import sh.calvin.reorderable.ReorderableItem
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

@Composable
fun FavoriteContacts(
    vm: PhoneScreenViewModel,
    modifier: Modifier = Modifier,
) {

    val hapticFeedback = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    var isDragging by remember { mutableStateOf(false) }
    var dragEndJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var originalOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    var lastUpdateTime by remember { mutableStateOf(0L) }

    val lazyGridState = rememberLazyGridState()
    val reorderableLazyGridState = rememberReorderableLazyGridState(lazyGridState) { from, to ->
        vm.dragFavoriteList = vm.dragFavoriteList.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }

        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }

    // Lưu thứ tự ban đầu khi component được tạo
    LaunchedEffect(vm.dragFavoriteList) {
        if (originalOrder.isEmpty() && vm.dragFavoriteList.isNotEmpty()) {
            originalOrder = vm.dragFavoriteList.map { it.key }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize(),
        state = lazyGridState,

    ) {
        items(vm.dragFavoriteList, key = { it.key }) {
            ReorderableItem(reorderableLazyGridState, key = it.key) { item ->

                DraggableContactItem(
                    item = it,
                    modifier = Modifier.draggableHandle(
                        onDragStarted = {
                            isDragging = true
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        },
                        onDragStopped = {
                            isDragging = false
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                            
                            // Hủy job cũ nếu có
                            dragEndJob?.cancel()
                            
                            // Tạo job mới để delay cập nhật database
                            dragEndJob = coroutineScope.launch {
                                delay(800) // Đợi 800ms để đảm bảo kéo thả thực sự hoàn tất
                                if (!isDragging) {
                                    // Kiểm tra xem thứ tự có thay đổi không
                                    val currentOrder = vm.dragFavoriteList.map { it.key }
                                    val currentTime = System.currentTimeMillis()
                                    
                                    if (currentOrder != originalOrder && 
                                        currentTime - lastUpdateTime > 1000) { // Debounce 1 giây
                                        // Chỉ cập nhật database khi thứ tự thực sự thay đổi và đã qua debounce
                                        vm.updateFavoriteContactsOrder()
                                        originalOrder = currentOrder
                                        lastUpdateTime = currentTime
                                    }
                                }
                            }
                        },
                    ),
                )
            }
        }
    }
}
