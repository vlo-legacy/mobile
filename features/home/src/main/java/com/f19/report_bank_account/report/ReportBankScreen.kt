package com.f19.report_bank_account.report

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.designsystem.components.button.SolidButton
import com.f19.designsystem.components.textfield.FTextField
import com.f19.model.common.Resource
import com.f19.model.response.BankInfoDomainEntity
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportBankScreen(
    navController: NavController,
    onBackPressed: () -> Unit,
    viewModel: ReportBankAccountViewModel = hiltViewModel()
) {
    val uiModel by viewModel.uiModel.collectAsState()
    val listBankState by viewModel.listBankState.collectAsState()
    val reportBankState by viewModel.reportBankState.collectAsState()
    
    var showBankDropdown by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    // Hiển thị dialog thành công khi báo cáo thành công
    LaunchedEffect(reportBankState) {
        val currentReportBankState = reportBankState
        if (currentReportBankState is Resource.Success) {
            showSuccessDialog = true
        }
    }
    
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Báo cáo tài khoản lừa đảo",
                            style = TextStyle(
                                fontSize = 18.sp,
                                lineHeight = 18.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),
                                letterSpacing = 0.25.sp,
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackPressed) {
                            Icon(
                                painterResource(R.drawable.ic_back),
                                contentDescription ="Back",
                                tint = Color(0xFF595959)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    )
                )
                HorizontalDivider(
                    color = Color(0xfff5f5f5)
                )
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Form báo cáo
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Chọn ngân hàng
                Column {
                    Text(
                        text = "Chọn ngân hàng *",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Box {
                        OutlinedTextField(
                            value = if (uiModel.selectedBank.name.isBlank()) "Chọn ngân hàng" else uiModel.selectedBank.name,
                            onValueChange = { },
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clickable {
                                    showBankDropdown = true
                                },
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = fzPoppins,
                                color = if (uiModel.selectedBank.name.isBlank()) Color(0xFFA1A1A1) else Color(0xFF333333)
                            ),
                            trailingIcon = {
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown",
                                    tint = Color(0xFF666666)
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF24A85D),
                                unfocusedBorderColor = Color(0xFFE0E0E0),
                                focusedTextColor = Color(0xFF333333),
                                unfocusedTextColor = Color(0xFF333333)
                            )
                        )

                        // Dropdown menu - đặt trong Box với offset
                        DropdownMenu(
                            expanded = showBankDropdown,
                            onDismissRequest = {
                                showBankDropdown = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            val currentListBankState = listBankState
                            when (currentListBankState) {
                                is Resource.Loading -> {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Đang tải...",
                                                style = TextStyle(
                                                    fontSize = 14.sp,
                                                    fontFamily = fzPoppins,
                                                    color = Color(0xFF666666)
                                                )
                                            )
                                        },
                                        onClick = { }
                                    )
                                }
                                is Resource.Success -> {
                                    val banks = currentListBankState.data?.content ?: emptyList()
                                    banks.forEach { bank ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    bank.name,
                                                    style = TextStyle(
                                                        fontSize = 14.sp,
                                                        fontFamily = fzPoppins,
                                                        color = Color(0xFF333333)
                                                    )
                                                )
                                            },
                                            onClick = {
                                                viewModel.onSelectBank(bank)
                                                showBankDropdown = false
                                            }
                                        )
                                    }
                                }
                                is Resource.Error -> {
                                    DropdownMenuItem(
                                        text = { 
                                            Text(
                                                "Lỗi tải danh sách ngân hàng",
                                                style = TextStyle(
                                                    fontSize = 14.sp,
                                                    fontFamily = fzPoppins,
                                                    color = Color(0xFFE53E3E)
                                                )
                                            )
                                        },
                                        onClick = { }
                                    )
                                }
                                else -> {}
                            }
                        }
                    }
                }
                
                // Số tài khoản
                Column {
                    Text(
                        text = "Số tài khoản *",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    FTextField(
                        value = uiModel.accountNumber,
                        onValueChange = viewModel::onAccountNumberChange,
                        placeholder = "Nhập số tài khoản",
                        keyboardType = KeyboardType.Number
                    )
                }
                
                // Tên tài khoản
                Column {
                    Text(
                        text = "Tên tài khoản *",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    FTextField(
                        value = uiModel.accountName,
                        onValueChange = viewModel::onAccountNameChange,
                        placeholder = "Nhập tên tài khoản"
                    )
                }
                
                // Lý do báo cáo
                Column {
                    Text(
                        text = "Lý do báo cáo *",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = uiModel.reportReason,
                        onValueChange = viewModel::onReportReasonChange,
                        placeholder = {
                            Text(
                                "Nhập lý do báo cáo",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = fzPoppins,
                                    color = Color(0xFFA1A1A1)
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = fzPoppins,
                            color = Color(0xFF333333)
                        ),
                        maxLines = 4,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF24A85D),
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedTextColor = Color(0xFF333333),
                            unfocusedTextColor = Color(0xFF333333)
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Nút báo cáo
            val currentReportBankState = reportBankState
            SolidButton(
                onClick = viewModel::reportBank,
                text = "Báo cáo",
                enabled = uiModel.isEnabledReportButton,
                isLoading = currentReportBankState is Resource.Loading,
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color(0xFF24A85D),
                contentColor = Color.White
            )
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
    
    // Dialog thành công
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = {
                Text(
                    text = "Thành công",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                )
            },
            text = {
                Text(
                    text = "Báo cáo tài khoản ngân hàng đã được gửi thành công. Cảm ơn bạn đã đóng góp!",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        color = Color(0xFF666666)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { 
                        showSuccessDialog = false
                        navController.navigateUp()
                    }
                ) {
                    Text(
                        text = "Đóng",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF24A85D)
                        )
                    )
                }
            }
        )
    }
    
    // Dialog lỗi
    val currentReportBankState = reportBankState
    if (currentReportBankState is Resource.Error) {
        AlertDialog(
            onDismissRequest = { /* Không cho phép đóng khi có lỗi */ },
            title = {
                Text(
                    text = "Lỗi",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE53E3E)
                    )
                )
            },
            text = {
                Text(
                    text = "Có lỗi xảy ra khi gửi báo cáo. Vui lòng thử lại sau.",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        color = Color(0xFF666666)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { /* Reset error state */ }
                ) {
                    Text(
                        text = "Thử lại",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF24A85D)
                        )
                    )
                }
            }
        )
    }
}
