package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.key
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.f19.phone.ui.viewmodel.PhoneScreenViewModel
import com.f19.resource.R
import fzPoppins
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
//import sh.calvin.reorderable.reorderable
import sh.calvin.reorderable.rememberReorderableLazyGridState


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavoriteContacts(
    vm: PhoneScreenViewModel,
    modifier: Modifier = Modifier,
) {
//    val state = rememberReorderableLazyGridState(
//        onMove = { fromIndex, toIndex ->
//            vm.moveFavorite(fromIndex, toIndex)
//        }
//    )
//    var selectedItem by remember { mutableStateOf<ItemData?>(null) }
//
//    LazyVerticalGrid(
//        columns = GridCells.Fixed(3),
//        state = state.gridState,
//        contentPadding = PaddingValues(horizontal = 12.dp),
//        verticalArrangement = Arrangement.spacedBy(12.dp),
//        horizontalArrangement = Arrangement.spacedBy(12.dp),
//        modifier = modifier
//            .fillMaxSize()
//            .reorderable(state)
//    ) {
//        items(vm.dragFavoriteList, { it.key }) { item ->
//            if(item.isLocked){
//                key(item.key) {
//                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                        Box(
//                            contentAlignment = Alignment.Center,
//                            modifier = Modifier
//                                .aspectRatio(1f)
//                                .background(Color(0xFFF0F0F0), shape = CircleShape)
//                                .clip(CircleShape)
//                                .clickable { /* TODO: open add screen */ }
//                        ) {
//                            Image(
//                                painter = painterResource(id = R.drawable.ic_add),
//                                modifier= Modifier.fillMaxSize(),
//                                contentDescription = null,
//                            )
//                        }
//                        Spacer(modifier = Modifier.size(8.dp))
//                        Text(
//                            text = "Thêm",
//                            textAlign = TextAlign.Center,
//                            style = TextStyle(
//                                fontSize = 14.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xff374151),
//                            )
//                        )
//                    }
//                }
//            }else{
//                key(item.key) {
//                    ReorderableItem(state, item.key) { isDragging ->
//                        DraggableContactItem(
//                            item=item,
//                            onClick = {
//                                selectedItem = item
//                            },
//                            state=state
//                        )
//                    }
//                }
//            }
//        }
//    }
//
//    selectedItem?.let { item ->
//        ContactOptionsDialog(
//            contact = item,
//            onDismiss = { selectedItem = null },
//            onRemove = {
//                vm.removeFavoriteItem(item)
//                selectedItem = null
//            }
//        )
//    }
}