package com.f19.add_favorite_contact.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.add_favorite_contact.ui.event.AddFavoriteContactEvent
import com.f19.add_favorite_contact.ui.viewmodel.AddFavoriteContactViewModel
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.button.GradientButton
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFavoriteContactScreen(
    onBackPressed: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<AddFavoriteContactViewModel>()
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            onBackPressed()
        }
    }

    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            // Có thể hiển thị snackbar hoặc toast ở đây
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Thêm vào yêu thích",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600)
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onBackPressed }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Spacer(modifier = Modifier.height(20.dp))
                
                // Icon
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(40.dp))
                        .background(Color(0xFFE3F2FD)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_star),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF1976D2)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Title
                Text(
                    text = "Thêm liên hệ yêu thích",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(600),
                        textAlign = TextAlign.Center
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Subtitle
                Text(
                    text = "Nhập thông tin liên hệ để thêm vào danh sách yêu thích",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = fzPoppins,
                        color = Color(0xFF666666),
                        textAlign = TextAlign.Center
                    )
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Form
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        // Phone Number Field
                        OutlinedTextField(
                            value = uiState.phoneNumber,
                            onValueChange = { 
                                viewModel.onEvent(AddFavoriteContactEvent.PhoneNumberChanged(it))
                            },
                            label = {
                                Text(
                                    text = "Số điện thoại",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = fzPoppins
                                    )
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "Nhập số điện thoại",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = fzPoppins,
                                        color = Color(0xFF999999)
                                    )
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1976D2),
                                unfocusedBorderColor = Color(0xFFE0E0E0),
                                focusedLabelColor = Color(0xFF1976D2),
                                unfocusedLabelColor = Color(0xFF666666)
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = fzPoppins
                            ),
                            isError = uiState.phoneNumber.isNotBlank() && !uiState.isPhoneNumberValid
                        )
                        
                        if (uiState.phoneNumber.isNotBlank() && !uiState.isPhoneNumberValid) {
                            Text(
                                text = "Số điện thoại không hợp lệ",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = fzPoppins,
                                    color = Color(0xFFD32F2F)
                                ),
                                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Contact Name Field
                        OutlinedTextField(
                            value = uiState.contactName,
                            onValueChange = { 
                                viewModel.onEvent(AddFavoriteContactEvent.ContactNameChanged(it))
                            },
                            label = {
                                Text(
                                    text = "Tên liên hệ",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = fzPoppins
                                    )
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "Nhập tên liên hệ",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = fzPoppins,
                                        color = Color(0xFF999999)
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1976D2),
                                unfocusedBorderColor = Color(0xFFE0E0E0),
                                focusedLabelColor = Color(0xFF1976D2),
                                unfocusedLabelColor = Color(0xFF666666)
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = fzPoppins
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Submit Button
//                        GradientButton(
//                            onClick = {
//                                focusManager.clearFocus()
//                                viewModel.onEvent(AddFavoriteContactEvent.SubmitForm)
//                            },
//                            enabled = uiState.isFormValid && !uiState.isLoading,
//                            modifier = Modifier.fillMaxWidth(),
//                            text = if (uiState.isLoading) "Đang thêm..." else "Thêm vào yêu thích",
//                            isLoading = uiState.isLoading
//                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Error Message
                if (uiState.error != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
//                            Icon(
//                                painter = painterResource(id = R.drawable.ic_error),
//                                contentDescription = null,
//                                tint = Color(0xFFD32F2F),
//                                modifier = Modifier.size(20.dp)
//                            )
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Text(
                                text = uiState.error!!,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = fzPoppins,
                                    color = Color(0xFFD32F2F)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            
                            IconButton(
                                onClick = { viewModel.onEvent(AddFavoriteContactEvent.ClearError) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Đóng",
                                    tint = Color(0xFFD32F2F),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
} 