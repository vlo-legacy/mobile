package com.f19.chat.message.view.widget

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.f19.chat.message.view.ImagePreviewScreen
import com.f19.chat.message.viewmodel.Attachment
import com.f19.chat.message.viewmodel.MessageAttachment
import fzPoppins

@Composable
fun MmsPreview(
    attachment: MessageAttachment,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showImagePreview by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    
    Box(
        modifier = modifier
            .widthIn(max = 200.dp)
            .wrapContentSize()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.dp,
                color = Color(0xFF2196F3),
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            // Show text if available
            if (attachment.text.isNotEmpty()) {
                Text(
                    text = attachment.text,
                                                        style = TextStyle(
                                        fontSize = 15.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color.Black
                                    ),
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                if (attachment.attachments.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            // Show attachments
            if (attachment.attachments.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(attachment.attachments) { fileAttachment ->
                        when {
                            fileAttachment.mimetype.startsWith("image/") -> {
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .clickable {
                                            selectedImageUri = fileAttachment.getUri()
                                            showImagePreview = true
                                        }
                                ) {
                                    AsyncImage(
                                        model = fileAttachment.getUri(),
                                        contentDescription = "Image attachment",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                            fileAttachment.mimetype.startsWith("video/") -> {
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .background(Color.Black, RoundedCornerShape(8.dp))
                                        .clickable {
                                            Toast.makeText(context, "Mở video", Toast.LENGTH_SHORT).show()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "▶",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontFamily = fzPoppins
                                    )
                                }
                            }
                            else -> {
                                // Other file types
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                                        .clickable {
                                            Toast.makeText(context, "Mở file: ${fileAttachment.filename}", Toast.LENGTH_SHORT).show()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "📎",
                                            fontSize = 20.sp,
                                            fontFamily = fzPoppins
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = fileAttachment.filename.ifEmpty { "File" },
                                            fontSize = 10.sp,
                                            fontFamily = fzPoppins,
                                            color = Color.Gray,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Show image preview dialog
    if (showImagePreview && selectedImageUri != null) {
        ImagePreviewScreen(
            imageUri = selectedImageUri!!,
            onDismiss = {
                showImagePreview = false
                selectedImageUri = null
            }
        )
    }
}