package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.f19.call.model.contacts.Contact
import com.f19.resource.R
import fzPoppins
import sh.calvin.reorderable.ReorderableLazyGridState
//import sh.calvin.reorderable.draggableHandle

//@OptIn(ExperimentalFoundationApi::class)
//@Composable
//fun DraggableContactItem(
//    item: ItemData,
//    onClick: () -> Unit,
//    state: ReorderableLazyGridState
//) {
//
//    Column (
//        horizontalAlignment = Alignment.CenterHorizontally
//    ){
//        Box(
//            contentAlignment = Alignment.Center,
//            modifier = Modifier
//                .draggableHandle(state)
//                .aspectRatio(1f)
//                .background(Color(0xFF1E2B4C), shape = CircleShape)
//                .clip(CircleShape)
//                .combinedClickable(
//                    onClick = onClick,
//                ),
//        ) {
//            if(item.photoUri.isEmpty()){
//                Icon(
//                    painter = painterResource(id = R.drawable.ic_call_test),
//                    contentDescription = null,
//                    modifier= Modifier.fillMaxSize(),
//                    tint = Color.Gray,
//                )
//            }else{
//                AsyncImage(
//                    model = item.photoUri,
//                    contentDescription = null,
//                    contentScale = ContentScale.Crop,
//                    modifier = Modifier
//                        .clip(CircleShape)
//                        .fillMaxSize()
//                )
//            }
//        }
//        Spacer(modifier= Modifier.size(8.dp))
//        Text(
//            text = item.title,
//            textAlign = TextAlign.Center,
//            style = TextStyle(
//                fontSize = 14.sp,
//                fontFamily = fzPoppins,
//                fontWeight = FontWeight(400),
//                color = Color(0xff374151),
//            )
//        )
//    }
//}
