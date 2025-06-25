package com.f19.phone.ui.view.component.favorite_contacts

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.f19.call.model.contacts.Contact

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraggableContactItem(
    contact: Contact,
    onClick: () -> Unit,
    onDragEnd: (fromIndex: Int, toIndex: Int) -> Unit,
    index: Int
) {
    val state = rememberDraggableState { delta -> }
//    val context = LocalContext.current

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(Color(0xFF1E2B4C))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
//                    Toast.makeText(context, "Giữ và kéo để sắp xếp", Toast.LENGTH_SHORT).show()
                    // Bạn có thể tích hợp thêm DragDropList hoặc sử dụng Accompanist Reorderable
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = contact.name.take(1),
            fontSize = 28.sp,
            color = Color.White
        )
    }
}
