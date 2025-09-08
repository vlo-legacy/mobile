package com.f19.call.activity.call.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreOptionsBottomSheet(
    controlsSingleCall: Boolean,
    controlsTwoCalls: Boolean,
    onOpenHome: () -> Unit,
    onDismiss: () -> Unit,
    onChangeCall: () -> Unit,
    onMergeCalls: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        contentColor = Color.Black
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "Tùy chọn cuộc gọi",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color.Black
                ),
                modifier = Modifier.padding(bottom = 20.dp)
            )
            
            // Row chứa các button nằm ngang
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Button Thêm cuộc gọi
                if(controlsSingleCall){
                    MoreOptionItem(
                        icon = R.drawable.ic_add_call_dialer,
                        label = "Thêm cuộc gọi",
                        onClick = {
                            onDismiss()
                            onOpenHome()
                        }
                    )
                }

                if(controlsTwoCalls){
                    MoreOptionItem(
                        icon = R.drawable.ic_add_call_dialer,
                        label = "Đổi cuộc gọi",
                        onClick = {
                            onDismiss()
                            onChangeCall()
                        }
                    )

                    MoreOptionItem(
                        icon = R.drawable.ic_add_call_dialer,
                        label = "Gộp",
                        onClick = {
                            onDismiss()
                            onMergeCalls()
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MoreOptionItem(
    icon: Int,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            tint = Color.Black,
            modifier = Modifier.size(32.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = label,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        )
    }
}
