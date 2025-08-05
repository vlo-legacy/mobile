package com.f19.chat.message.view.widget

import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.f19.resource.R
import fzPoppins

@Composable
fun AttachmentPicker(
    onDismiss: () -> Unit,
    onImageSelected: (Uri) -> Unit,
    onVideoSelected: (Uri) -> Unit,
    onAudioSelected: (Uri) -> Unit,
    onFileSelected: (Uri) -> Unit,
    onCameraClick: () -> Unit,
    onVideoRecordClick: () -> Unit,
    onAudioRecordClick: () -> Unit,
    onContactSelected: () -> Unit
) {
    val context = LocalContext.current
    
    // Launchers for different content types
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onImageSelected(it) }
        onDismiss()
    }
    
    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onVideoSelected(it) }
        onDismiss()
    }
    
    val audioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onAudioSelected(it) }
        onDismiss()
    }
    
    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onFileSelected(it) }
        onDismiss()
    }
    
    val audioRecordingLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onAudioSelected(it) }
        onDismiss()
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(Color.White)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "Chọn đính kèm",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color.Black
                    ),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            
            // Camera options
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Camera
                    AttachmentOption(
                        icon = Icons.Default.CameraAlt,
                        label = "Chụp ảnh",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onCameraClick()
                            onDismiss()
                        }
                    )
                    
                    // Video recording
                    AttachmentOption(
                        icon = Icons.Default.Videocam,
                        label = "Quay video",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onVideoRecordClick()
                            onDismiss()
                        }
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Gallery options
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Gallery images
                    AttachmentOption(
                        icon = Icons.Default.Photo,
                        label = "Hình ảnh",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            imageLauncher.launch("image/*")
                        }
                    )
                    
                    // Gallery videos
                    AttachmentOption(
                        icon = Icons.Default.VideoLibrary,
                        label = "Video",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            videoLauncher.launch("video/*")
                        }
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Audio options
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Record audio
                    AttachmentOption(
                        icon = Icons.Default.Mic,
                        label = "Ghi âm",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            audioRecordingLauncher.launch("audio/*")
                        }
                    )
                    
                    // Audio files
                    AttachmentOption(
                        icon = Icons.Default.AudioFile,
                        label = "File âm thanh",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            audioLauncher.launch("audio/*")
                        }
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // File option
            item {
                AttachmentOption(
                    icon = Icons.Default.AttachFile,
                    label = "File khác",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        fileLauncher.launch("*/*")
                    }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Contact option
            item {
                AttachmentOption(
                    icon = Icons.Default.Person,
                    label = "Chọn liên hệ",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onContactSelected()
                        onDismiss()
                    }
                )
            }
        }
        
        // Cancel button at bottom
        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Hủy",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color.Gray
                )
            )
        }
    }
}

@Composable
private fun AttachmentOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F5F5)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF24A85D),
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(500),
                    color = Color.Black
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
} 