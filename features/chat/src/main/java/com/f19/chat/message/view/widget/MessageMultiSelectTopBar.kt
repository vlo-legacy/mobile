package com.f19.chat.message.view.widget

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.chat.message.viewmodel.MessageViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageMultiSelectTopBar(
    selectedCount: Int,
    totalCount: Int,
    viewModel: MessageViewModel,
    onDeleteClick: () -> Unit
) {
    val context = LocalContext.current
    val allSelected = selectedCount == totalCount

    TopAppBar(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 10.dp),
        title = {
            Text(
                text = "$selectedCount mục",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fzPoppins,
                color = Color.Black
            )
        },
        navigationIcon = {
            IconButton(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .size(20.dp), 
                onClick = {
                    viewModel.toggleSelectionMode()
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "Đóng",
                    tint = Color.Black
                )
            }
        },
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Delete button
//                IconButton(
//                    modifier = Modifier
//                        .padding(horizontal = 3.dp)
//                        .size(20.dp),
//                    onClick = {
//                        android.util.Log.d("MessageMultiSelectTopBar", "Delete clicked")
//                        onDeleteClick()
//                    }
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_check_star),
//                        contentDescription = "Xóa",
//                        tint = Color.Black
//                    )
//                }

                // Select all / Deselect all button
                IconButton(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(20.dp),
                    onClick = {
                        if (allSelected) {
                            viewModel.deselectAllMessages()
                        } else {
                            viewModel.selectAllMessages()
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(id = if (allSelected) R.drawable.ic_select else R.drawable.ic_deselect),
                        contentDescription = if (allSelected) "Bỏ chọn tất cả" else "Chọn tất cả",
                        tint = if (!allSelected) Color.Black else Color(0xFF24A85D),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color.Black,
            navigationIconContentColor = Color.Black,
            actionIconContentColor = Color.Black
        )
    )
} 