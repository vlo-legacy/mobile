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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.textfield.FTextField
import com.f19.designsystem.constants.DeviceUtils

import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent

import com.f19.general_setting.black_list_account_number.ui.viewmodel.AddBlackListViewModel
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AddBlackListScreen(
    navController: NavController,
    viewModel: AddBlackListViewModel = hiltViewModel()
) {
    val banks = listOf("Vietcombank", "Techcombank", "BIDV")
    var selectedBank by remember { mutableStateOf<String?>(null) }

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
            Text(
                text = buildAnnotatedString {
                    append("Chọn ngân hàng")
                },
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
                options = banks,
                selectedOption = selectedBank,
                onOptionSelected = { selectedBank = it }
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = buildAnnotatedString {
                    append("Số tài khoản")
                },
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
                value = state.accountNumber,
                onValueChange = { viewModel.onEvent(AddBlackListEvent.UpdateAccountNumber(it)) },
                label = "Số tài khoản",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.weight(1f))
            GradientButton(
                text = "Lưu",
                gradient = Brush.horizontalGradient(
                    listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                ),
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 24.sp
                )
            )

            // Hiển thị error nếu có
            state.error?.let { error ->
                Text(
                    text = error,
                    color = Color.Red,
                    style = TextStyle(fontSize = 12.sp),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Spacer(Modifier.height(DeviceUtils.navigationBarHeight()+20.dp))
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankDropdown(
    options: List<String>,
    selectedOption: String?,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedOption ?: "Chọn ngân hàng",
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor() // bắt buộc
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF2F3F5),
                unfocusedContainerColor = Color(0xFFF2F3F5),
                focusedBorderColor = Color(0xFF24A85D),
                unfocusedBorderColor = Color(0x0A000000)
            ),
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontFamily = fzPoppins,
                color = if (selectedOption != null) Color.Black else Color.Gray
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        onOptionSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
