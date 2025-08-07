package com.f19.report_phone.ui.view

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.common.constants.NavRoute
import com.f19.designsystem.components.textfield.LTextField
import com.f19.report_phone.ui.event.ReportPhoneEvent
import com.f19.report_phone.ui.viewmodel.ReportPhoneViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPhoneScreen(
    navController: NavController,
    phoneNumber: String = "",
    viewModel: ReportPhoneViewModel
) {
    val state by viewModel.state.collectAsState()
    
    // Set phone number when screen loads
    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.onEvent(ReportPhoneEvent.SetPhoneNumber(phoneNumber))
        }
    }
    
    // Navigate back on success
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            navController.popBackStack()
        }
    }

    val emotions = listOf(
        "Không mong muốn" to R.drawable.ic_spam_lv1,
        "Mệt mỏi" to R.drawable.ic_spam_lv2, 
        "Phiền phức" to R.drawable.ic_spam_lv3,
        "Khó chịu vô cùng" to R.drawable.ic_spam_lv4
    )

    val disturbanceTypes = listOf(
        "Quảng Cáo" to R.drawable.ic_lightning,
        "Lừa đảo" to R.drawable.ic_forbidden,
        "Nháy máy" to R.drawable.ic_phone_call
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(NavRoute.HomeRoute.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Báo cáo số điện thoại",
// Heading 1
                style = TextStyle(
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(700),
                    color = Color(0xFF131313),

                    )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if(state.selectedEmotion==3) Color(0xfffce6e6) else Color(0x1FFCD20A)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        emotions.forEachIndexed { index, (text, iconRes) ->
                            val isSelected = state.selectedEmotion == index
                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = text,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable { viewModel.onEvent(ReportPhoneEvent.SetSelectedEmotion(index)) }
                                    .alpha(if (isSelected) 1f else 0.4f),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = emotions[state.selectedEmotion].first,
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = if(state.selectedEmotion==3) Color(0xFFE82B2E) else Color.Black
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Disturbance Type Section
            Text(
                text = "Loại làm phiền *",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959),

                    )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 3
            ) {
                disturbanceTypes.forEachIndexed { index, (text, iconRes) ->
                    val isSelected = state.selectedDisturbanceType == index
                    
                    Card(
                        modifier = Modifier
                            .wrapContentSize()
                            .clickable { viewModel.onEvent(ReportPhoneEvent.SetSelectedDisturbanceType(index)) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFfce6e6) else Color(0xFFF2F3F5)
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) Color(0xFFE82B2E) else Color.Transparent
                        ),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = text,
                                modifier = Modifier.size(20.dp),
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint( if (isSelected)Color(0xFFE82B2E) else Color.Black),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = text,
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    lineHeight = 24.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = if (isSelected)Color(0xFFE82B2E) else Color.Black
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Suggested Name Section
            Text(
                text = "Gợi ý tên phù hợp *",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color.Black
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LTextField(
                value = state.suggestedName,
                onValueChange = { viewModel.onEvent(ReportPhoneEvent.SetSuggestedName(it)) },
                placeholder = "Nhập tên gợi ý",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                enabled = true,
                onTap = { },
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${state.suggestedName.length}/50",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color.Gray
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Comment Section
            Text(
                text = "Để lại bình luận",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(600),
                    color = Color.Black
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LTextField(
                value = state.comment,
                onValueChange = { viewModel.onEvent(ReportPhoneEvent.SetComment(it)) },
                placeholder = "Nhập bình luận của bạn",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                enabled = true,
                onTap = { },
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Submit Button
            Button(
                onClick = {
                    viewModel.onEvent(ReportPhoneEvent.SubmitReport)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5722)
                ),
                shape = RoundedCornerShape(24.dp),
                enabled = !state.isLoading
            ) {
                Text(
                    text = if (state.isLoading) "Đang gửi..." else "Báo cáo ngay",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        color = Color.White
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
} 