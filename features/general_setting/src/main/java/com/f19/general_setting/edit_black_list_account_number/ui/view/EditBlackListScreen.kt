package com.f19.general_setting.edit_black_list_account_number.ui.view

import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.textfield.FTextField
import com.f19.designsystem.constants.DeviceUtils
import com.f19.general_setting.edit_black_list_account_number.ui.event.EditBlackListEvent
import com.f19.general_setting.edit_black_list_account_number.ui.viewmodel.EditBlackListViewModel
import com.f19.model.response.BankInfo
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun EditBlackListScreen(
    navController: NavController,
    viewModel: EditBlackListViewModel = hiltViewModel(),
    id: String,
    bankCode: String,
    accountName: String,
    accountNumber: String
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    // Hiển thị Toast khi successMessage thay đổi và quay lại
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { message ->
            Log.d("EditBlackListScreen", "Success message: $message")
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            navController.popBackStack()
            navController.popBackStack()
        }
    }
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sửa tài khoản đen",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF333333)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Text(
                text = "Chọn ngân hàng",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(Modifier.height(10.dp))
            BankDropdown(
                banks = state.banks,
                selectedBankCode = state.selectedBankCode,
                onBankSelected = { viewModel.onEvent(EditBlackListEvent.SelectBank(it)) }
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Số tài khoản",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(Modifier.height(5.dp))
            FTextField(
                value = state.accountNumber ?: "",
                onValueChange = { viewModel.onEvent(EditBlackListEvent.UpdateAccountNumber(it)) },
                label = "Số tài khoản",
                keyboardType = KeyboardType.Number
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Tên tài khoản",
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight(400),
                    color = Color(0xFF595959)
                )
            )
            Spacer(Modifier.height(5.dp))
            FTextField(
                value = state.accountName ?: "",
                onValueChange = { viewModel.onEvent(EditBlackListEvent.UpdateAccountName(it)) },
                label = "Tên tài khoản",
                keyboardType = KeyboardType.Text
            )
            Spacer(modifier = Modifier.weight(1f))
            GradientButton(
                text = "Lưu",
                gradient = Brush.horizontalGradient(
                    listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                ),
                onClick = { viewModel.onEvent(EditBlackListEvent.Submit(id)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
//                enabled = state.selectedBankCode != null &&
//                        !state.accountNumber.isNullOrBlank() &&
//                        !state.accountName.isNullOrBlank(),
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 24.sp
                )
            )
            state.error?.let { error ->
                Text(
                    text = error,
                    color = Color.Red,
                    style = TextStyle(fontSize = 12.sp),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Spacer(Modifier.height(DeviceUtils.navigationBarHeight() + 20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankDropdown(
    banks: List<BankInfo>,
    selectedBankCode: String?,
    onBankSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedBank = banks.find { it.code == selectedBankCode }
    Log.d("EditBlackListScreen", "BankDropdown - selectedBankCode: $selectedBankCode, selectedBank: $selectedBank")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedBank?.name ?: "Chọn ngân hàng",
            onValueChange = {},
            readOnly = true,
            leadingIcon = selectedBank?.let { bank ->
                {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("https://api6-vlo.osdev.cloud${bank.imageUrl}")
                            .crossfade(true)
                            .build(),
                        contentDescription = "Logo ngân hàng ${bank.name}",
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
                .height(56.dp)
                .border(
                    width = 1.dp,
                    color = if (selectedBank != null) Color(0xFF24A85D) else Color(0x0A000000),
                    shape = RoundedCornerShape(size = 100.dp)
                ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF2F3F5),
                unfocusedContainerColor = Color(0xFFF2F3F5),
                disabledContainerColor = Color(0xFFF2F3F5),
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                focusedTextColor = if (selectedBank != null) Color.Black else Color.Gray,
                unfocusedTextColor = if (selectedBank != null) Color.Black else Color.Gray
            ),
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                color = if (selectedBank != null) Color.Black else Color.Gray
            ),
            shape = RoundedCornerShape(size = 100.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            modifier = Modifier.background(Color.White),
            onDismissRequest = { expanded = false }
        ) {
            Surface(
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    banks.forEach { bank ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data("https://api6-vlo.osdev.cloud${bank.imageUrl}")
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Logo ngân hàng ${bank.name}",
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = bank.name,
                                        style = TextStyle(
                                            fontSize = 16.sp,
                                            fontFamily = fzPoppins,
                                            color = Color.Black
                                        )
                                    )
                                }
                            },
                            onClick = {
                                onBankSelected(bank.code)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}