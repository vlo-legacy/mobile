package com.f19.designsystem.components.dilog


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LDialog(
    titleText: String,
    descriptionText: String,
    confirmText: String,
    dismissText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = titleText,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight(500),
                    color = Color(0xFF333333)
                )
            )
        },
        text = {
            Text(
                text = descriptionText,
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight(400),
                    color = Color(0xB2000000)
                )
            )
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(32.dp)
                    .background(color = Color(0x33E23744), shape = RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                TextButton(
                    onClick = onConfirm,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Text(
                        text = confirmText,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(500),
                            color = Color(0xFFE23744),
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        },
        dismissButton = {
            Box(
                modifier = Modifier
                    .border(width = 1.dp, color = Color(0x1A000000), shape = RoundedCornerShape(size = 100.dp))
                    .height(32.dp)
                    .width(72.dp),
                contentAlignment = Alignment.Center
            ) {
                TextButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Text(
                        text = dismissText,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight(500),
                            color = Color(0xB2333333),
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        },
        containerColor = Color.White
    )
}