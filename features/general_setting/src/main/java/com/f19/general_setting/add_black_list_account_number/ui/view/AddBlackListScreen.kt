package com.f19.general_setting.black_list_account_number.ui.view

import android.annotation.SuppressLint
import android.app.TimePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent

import com.f19.general_setting.black_list_account_number.ui.viewmodel.AddBlackListViewModel
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AddBlackListScreen(
    navController: NavController,
    viewModel: AddBlackListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Thêm tài khoản đen",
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
            // Account Name
            OutlinedTextField(
                value = state.accountName,
                onValueChange = { viewModel.onEvent(AddBlackListEvent.UpdateAccountName(it)) },
                label = { Text("Tên tài khoản") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                textStyle = TextStyle(fontSize = 14.sp)
            )

            // Account Number
            OutlinedTextField(
                value = state.accountNumber,
                onValueChange = { viewModel.onEvent(AddBlackListEvent.UpdateAccountNumber(it)) },
                label = { Text("Số tài khoản") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                textStyle = TextStyle(fontSize = 14.sp)
            )

            // Bank Code
            OutlinedTextField(
                value = state.bankCode,
                onValueChange = { viewModel.onEvent(AddBlackListEvent.UpdateBankCode(it)) },
                label = { Text("Mã ngân hàng") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                textStyle = TextStyle(fontSize = 14.sp)
            )

            // Date Picker
            OutlinedTextField(
                value = state.date,
                onValueChange = {},
                label = { Text("Ngày") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                    .padding(bottom = 16.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                enabled = false // Disable direct input, use picker
            )
            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            // TODO: Implement date selection logic
                            showDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Hủy") }
                    }
                ) {
                    // TODO: Add DatePicker implementation
                }
            }

            // Time Picker
            OutlinedTextField(
                value = state.time,
                onValueChange = {},
                label = { Text("Giờ") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showTimePicker = true }
                    .padding(bottom = 16.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                enabled = false // Disable direct input, use picker
            )
            if (showTimePicker) {
//                TimePickerDialog(
//                    onDismissRequest = { showTimePicker = false },
//                    confirmButton = {
//                        TextButton(onClick = {
//                            // TODO: Implement time selection logic
//                            showTimePicker = false
//                        }) { Text("OK") }
//                    },
//                    dismissButton = {
//                        TextButton(onClick = { showTimePicker = false }) { Text("Hủy") }
//                    }
//                ) {
//                    // TODO: Add TimePicker implementation
//                }
            }

            // Submit Button
            Button(
                onClick = { viewModel.onEvent(AddBlackListEvent.Submit) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF24A85D))
            ) {
                Text(
                    text = "Lưu",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                )
            }

            // Hiển thị error nếu có
            state.error?.let { error ->
                Text(
                    text = error,
                    color = Color.Red,
                    style = TextStyle(fontSize = 12.sp),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}