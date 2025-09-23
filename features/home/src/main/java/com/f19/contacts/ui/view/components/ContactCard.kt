package com.f19.contacts.ui.view.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.f19.call.model.contacts.Contact
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactCard(contact: Contact, onDetail: () -> Unit,isInVlo :Boolean) {
    Column(modifier = Modifier.clickable { onDetail() }) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.width(20.dp))
            if (contact.photoUri.isNotEmpty()) {
                AsyncImage(
                    model = contact.photoUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
            }else{
                Box(

                ){
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8E8E8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contact.name.firstOrNull()?.uppercase() ?: "#",
                            style = TextStyle(
                                fontSize = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color(0xFF666666)
                            )
                        )
                    }
                    if (isInVlo) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_small), // ảnh bạn up lên
                            contentDescription = "Verified",
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.BottomEnd)
                                .offset(y = 6.dp, x = 3.dp)
                        )
                    }
                }
            }
            
            Spacer(Modifier.width(16.dp))
            Text(
                text = contact.name.ifBlank { contact.phoneNumbers.firstOrNull()?.value ?: "No Name" },
                style = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF131313)
                )
            )
            // Tên được chia thành hai phần với màu sắc khác nhau
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                val nameParts = contact.name.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
//                if (nameParts.size >= 2) {
//                    // Nếu có ít nhất 2 phần tên
//                    Row {
//                        Text(
//                            text = nameParts[0],
//                            style = TextStyle(
//                                fontSize = 16.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(500),
//                                color = Color(0xFF24A85D) // Màu xanh
//                            )
//                        )
//                        Text(
//                            text = " ${nameParts.drop(1).joinToString(" ")}",
//                            style = TextStyle(
//                                fontSize = 16.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(500),
//                                color = Color(0xFF131313) // Màu đen
//                            )
//                        )
//                    }
//                } else {
//                    // Nếu chỉ có 1 phần tên
//                    Text(
//                        text = contact.name,
//                        style = TextStyle(
//                            fontSize = 16.sp,
//                            lineHeight = 24.sp,
//                            fontFamily = fzPoppins,
//                            fontWeight = FontWeight(500),
//                            color = Color(0xFF24A85D) // Màu xanh
//                        )
//                    )
//                }
//            }
        }
        Spacer(Modifier.height(12.dp))
    }
}