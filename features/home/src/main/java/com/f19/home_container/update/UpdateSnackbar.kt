package com.f19.home_container.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun UpdateSnackbar(
    updateState: UpdateState,
    onCompleteUpdate: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    when (updateState) {
        is UpdateState.UpdateAvailable -> {
            if (!updateState.isImmediate) {
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2E2E2E))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Cập nhật có sẵn",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.W500
                            )
                            Text(
                                text = "Phiên bản mới đã có sẵn",
                                color = Color(0xFFBBBBBB),
                                fontSize = 12.sp
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onDismiss != null) {
                                TextButton(
                                    onClick = onDismiss,
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = Color(0xFFBBBBBB)
                                    )
                                ) {
                                    Text("Để sau", fontSize = 12.sp)
                                }
                            }
                            Button(
                                onClick = onCompleteUpdate,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4CAF50),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "Tải xuống",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.W600
                                )
                            }
                        }
                    }
                }
            }
        }

        is UpdateState.Downloading -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2E2E2E))
                    .padding(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Đang tải xuống cập nhật...",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W500
                        )
                        val progress = if (updateState.totalBytes > 0) {
                            updateState.bytesDownloaded.toFloat() / updateState.totalBytes.toFloat()
                        } else 0f
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    LinearProgressIndicator(
                        progress = if (updateState.totalBytes > 0) {
                            updateState.bytesDownloaded.toFloat() / updateState.totalBytes.toFloat()
                        } else 0f,
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF4CAF50),
                        trackColor = Color(0xFF424242)
                    )
                }
            }
        }

        is UpdateState.Downloaded -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2E2E2E))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Cập nhật đã sẵn sàng",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W500
                        )
                        Text(
                            text = "Khởi động lại để cài đặt",
                            color = Color(0xFFBBBBBB),
                            fontSize = 12.sp
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onDismiss != null) {
                            TextButton(
                                onClick = onDismiss,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color(0xFFBBBBBB)
                                )
                            ) {
                                Text("Để sau", fontSize = 12.sp)
                            }
                        }
                        Button(
                            onClick = onCompleteUpdate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "Khởi động lại",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.W600
                            )
                        }
                    }
                }
            }
        }

        is UpdateState.Installing -> {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2E2E2E))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Đang cài đặt cập nhật...",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W500
                    )
                    LinearProgressIndicator(
                        modifier = Modifier.weight(1f).padding(start = 16.dp),
                        color = Color(0xFF4CAF50),
                        trackColor = Color(0xFF424242)
                    )
                }
            }
        }
//
//        is UpdateState.Failed -> {
//            Box(
//                modifier = modifier
//                    .fillMaxWidth()
//                    .padding(16.dp)
//                    .clip(RoundedCornerShape(12.dp))
//                    .background(Color(0xFF2E2E2E))
//                    .padding(16.dp)
//            ) {
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Column {
//                        Text(
//                            text = "Cập nhật thất bại",
//                            color = Color(0xFFFF6B6B),
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.W500
//                        )
//                        Text(
//                            text = "Vui lòng thử lại sau",
//                            color = Color(0xFFBBBBBB),
//                            fontSize = 12.sp
//                        )
//                    }
//                    if (onDismiss != null) {
//                        TextButton(
//                            onClick = onDismiss,
//                            colors = ButtonDefaults.textButtonColors(
//                                contentColor = Color(0xFFBBBBBB)
//                            )
//                        ) {
//                            Text("Đóng", fontSize = 12.sp)
//                        }
//                    }
//                }
//            }
//        }

        else -> {
            // No UI for Idle, Checking, Completed, Cancelled states
        }
    }
} 