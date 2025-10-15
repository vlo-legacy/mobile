package com.f19.report_phone.ui.view

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.TextFieldDefaults
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.constants.NavRoute
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.components.textfield.LTextField
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.report_phone.ui.event.ReportPhoneEvent
import com.f19.report_phone.ui.viewmodel.ReportPhoneViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPhoneScreen(
    phoneNumber: String = "",
    onBackPressed: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<ReportPhoneViewModel>()
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    val interactionSource = remember { MutableInteractionSource() }
    val isSuggestedNameFocused by interactionSource.collectIsFocusedAsState()

    val commentInteractionSource = remember { MutableInteractionSource() }
    val isCommentFocused by commentInteractionSource.collectIsFocusedAsState()
    
    // Set phone number when screen loads
    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.onEvent(ReportPhoneEvent.SetPhoneNumber(phoneNumber))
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

    val successMessage by remember {
        derivedStateOf {
            state.success?.takeIf { it.isNotEmpty() }
        }
    }

    val errorMessage by remember {
        derivedStateOf {
            state.error?.takeIf { it.isNotEmpty() }
        }
    }

    LaunchedEffect(key1 = successMessage) {
        successMessage?.let { success ->
//            snackbarViewModel.showSuccess(
//                message = success,
//            )
            Toast.makeText(context, success, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
            
            // Tự động navigate up sau khi báo cáo thành công
            onBackPressed()
        }
    }

    LaunchedEffect(key1 = errorMessage) {
        errorMessage?.let { errMsg ->
//            snackbarViewModel.showError(
//                message = errMsg,
//            )
            Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackPressed) {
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .outsideClickHideKeyboard()
                    .padding(paddingValues)
                    .imePadding()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                item {
                    Text(
                        text = "Báo cáo số điện thoại",
                        style = TextStyle(
                            fontSize = 28.sp,
                            lineHeight = 36.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(700),
                            color = Color(0xFF131313),

                            )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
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
                    Text(
                        text = "Gợi ý tên phù hợp *",
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF595959),

                            )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TextField(
                        value = state.suggestedName,
                        onValueChange = { viewModel.onEvent(ReportPhoneEvent.SetSuggestedName(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = Color(0x0A000000),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .border(
                                width = if (isSuggestedNameFocused) 1.dp else 0.dp,
                                color = if (isSuggestedNameFocused) Color(0xFF4CAF50) else Color.Transparent,
                                shape = RoundedCornerShape(24.dp)
                            ),
                        textStyle = TextStyle(
                            color = Color(0xFF000000),
                            fontSize = 16.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400)
                        ),
                        colors = TextFieldDefaults.textFieldColors(
                            backgroundColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = Color.Black,
                            placeholderColor = Color(0xFF9E9E9E)
                        ),
                        placeholder = {
                            Text(
                                "Nhập tên gợi ý",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400)
                                )
                            )
                        },
                        interactionSource = interactionSource,
                        trailingIcon = {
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
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Để lại bình luận",
                        style = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400),
                            color = Color(0xFF595959),

                            )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextField(
                        value = state.comment,
                        onValueChange = { viewModel.onEvent(ReportPhoneEvent.SetComment(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .background(
                                color = Color(0x0A000000), // Nền xám nhạt
                                shape = RoundedCornerShape(24.dp)
                            )
                            .border(
                                width = if (isCommentFocused) 1.dp else 0.dp,
                                color = if (isCommentFocused) Color(0xFF4CAF50) else Color.Transparent,
                                shape = RoundedCornerShape(24.dp)
                            ),
                        textStyle = TextStyle(
                            color = Color(0xFF000000), // Màu chữ đen
                            fontSize = 16.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(400)
                        ),
                        colors = TextFieldDefaults.textFieldColors(
                            backgroundColor = Color.Transparent, // Bỏ nền mặc định
                            focusedIndicatorColor = Color.Transparent, // Bỏ viền khi focus
                            unfocusedIndicatorColor = Color.Transparent, // Bỏ viền khi unfocus
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = Color.Black,
                            placeholderColor = Color(0xFF9E9E9E)
                        ),
                        placeholder = {
                            Text(
                                "Đừng nghe máy",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400)
                                )
                            )
                        },
                        interactionSource = commentInteractionSource,
                        maxLines = 4,
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = {
                            viewModel.onEvent(ReportPhoneEvent.SubmitReport)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE82B2E)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        enabled = !state.isLoading
                    ) {
                        Text(
                            text = "Báo cáo ngay",
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
} 