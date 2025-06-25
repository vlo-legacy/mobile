package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import org.burnoutcrew.reorderable.ReorderableItem
import org.burnoutcrew.reorderable.detectReorderAfterLongPress
import org.burnoutcrew.reorderable.rememberReorderableLazyGridState
import org.burnoutcrew.reorderable.reorderable


@Composable
fun VerticalGrid(
    vm: PhoneScreenViewModel,
    modifier: Modifier = Modifier,
    ls: List<ItemData>
) {
    var dogs by mutableStateOf(ls)
    val state = rememberReorderableLazyGridState(onMove = vm::moveFavorite, canDragOver = vm::isFavoriteDragEnabled)
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = state.gridState,
        contentPadding = PaddingValues(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.reorderable(state)
    ) {
        items(dogs, { it.key }) { item ->
            if (item.isLocked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(100.dp)
                        .background(MaterialTheme.colors.surface)
                ) {
                    Text(item.title)
                }
            } else {
                ReorderableItem(state, item.key) { isDragging ->
                    val elevation = animateDpAsState(if (isDragging) 8.dp else 0.dp)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .shadow(elevation.value)
                            .aspectRatio(1f)
                            .background(MaterialTheme.colors.primary)
                            .detectReorderAfterLongPress(state)
                    ) {
                        Text(item.title)
                    }
                }
            }
        }
    }
}