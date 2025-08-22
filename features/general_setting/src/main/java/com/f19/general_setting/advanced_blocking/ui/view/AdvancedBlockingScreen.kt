package com.f19.general_setting.advanced_blocking.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.button.OutlinedCommonButton
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.general_setting.advanced_blocking.ui.state.Page
import com.f19.general_setting.advanced_blocking.ui.view.widget.AdvanceInputField
import com.f19.general_setting.advanced_blocking.ui.viewmodel.AdvancedBlockingViewModel
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedBlockingScreen(
    navController: NavController,
    page: String,
    viewModel: AdvancedBlockingViewModel,
    snackbarViewModel: AppSnackbarViewModel,
) {
    // Load countries khi page là BLOCK_BY_COUNTRY
    LaunchedEffect(page) {
        if (page == Page.BLOCK_BY_COUNTRY.value) {
            viewModel.loadCountries()
        }
    }

    val state by viewModel.state.collectAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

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
            snackbarViewModel.showSuccess(
                message = success,
            )
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(key1 = errorMessage) {
        errorMessage?.let { errMsg ->
            snackbarViewModel.showError(
                message = errMsg,
            )
            viewModel.clearMessage()
        }
    }
    LoadingOverlay(isLoading = state.isLoading, title = "Loading ..."){
        Scaffold (modifier = Modifier.outsideClickHideKeyboard()){ padding ->
            Box(modifier = Modifier.padding(padding)) {
                Column {
                    Spacer(modifier = Modifier.size(5.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .height(42.dp)
                    ) {
                        Image(
                            modifier = Modifier
                                .clickable {
                                    navController.navigateUp()
                                },
                            painter = painterResource(id = R.drawable.ic_close),
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.size(16.dp))
                        Text(
                            text = when (page) {
                                Page.BLOCK_BY_SERIAL.value -> "Chặn theo seri số"
                                Page.BLOCK_BY_COUNTRY.value -> "Chặn theo mã quốc gia"
                                Page.BLOCK_BY_KEY_WORD.value -> "Chặn một số bất kỳ"
                                else -> "Chặn theo seri số"
                            },
                            style = TextStyle(
                                fontSize = 18.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333),

                                letterSpacing = 0.25.sp,
                            )
                        )
                    }
                    Divider(
                        color = Color(0xFFF2F3F5),
                        thickness = 1.dp
                    )
                    Spacer(modifier = Modifier.size(16.dp))
                    when (page) {
                        Page.BLOCK_BY_SERIAL.value -> {
                            AdvanceInputField(
                                hint = "Các số điện thoại bắt đầu với",
                                value = state.selectedMatchType,
                                rightIconResId = R.drawable.ic_drop_down,
                                getDropdownData = {
                                    listOf("Bắt đầu với", "Kết thúc với", "Chứa kí tự")
                                },
                                onDropdownSelect = { selected ->
                                    viewModel.updateSelectedMatchType(selected)
                                }
                            )
                            Spacer(modifier = Modifier.size(24.dp))
                            Box(
                                modifier = Modifier
                                    .padding(start = 20.dp, end = 20.dp)
                                    .fillMaxWidth()
                                    .background(Color(0x40ADA4A4), RoundedCornerShape(100.dp))
                                    .border(
                                        width = 1.dp,
                                        color = if (isFocused) Color(0xFF24A85D) else Color.Transparent,
                                        shape = RoundedCornerShape(100.dp)
                                    )
                            ) {
                                BasicTextField(
                                    value = state.blockValue,
                                    onValueChange = { value ->
                                        viewModel.updateBlockValue(value)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Transparent)
                                        .padding(horizontal = 20.dp, vertical = 16.dp)
                                        .focusRequester(focusRequester)
                                        .onFocusChanged { focusState ->
                                            isFocused = focusState.isFocused
                                        },
                                    textStyle = TextStyle(
                                        fontFamily = fzPoppins, fontSize = 16.sp, color = Color.Black
                                    ),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (state.blockValue.isEmpty()) {
                                                Text(
                                                    text = "Nhập số điện thoại cần chặn",
                                                    style = TextStyle(
                                                        fontSize = 16.sp,
                                                        lineHeight = 24.sp,
                                                        fontFamily = fzPoppins,
                                                        fontWeight = FontWeight(400),
                                                        color = Color(0xFF333333)
                                                    )
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }
                        }

                        Page.BLOCK_BY_COUNTRY.value -> {
                            AdvanceInputField(
                                hint = "Chọn một quốc gia",
                                value = state.selectedCountry?.name ?: "",
                                rightIconResId = R.drawable.ic_drop_down,
                                getDropdownData = {
                                    state.countries.map { it.name }
                                },
                                onDropdownSelect = { selectedCountryName ->
                                    val selectedCountry =
                                        state.countries.find { it.name == selectedCountryName }
                                    selectedCountry?.let { country ->
                                        viewModel.updateSelectedCountry(country)
                                    }
                                }
                            )
                        }

                        Page.BLOCK_BY_KEY_WORD.value -> {
                            Box(
                                modifier = Modifier
                                    .padding(start = 20.dp, end = 20.dp)
                                    .fillMaxWidth()
                                    .background(Color(0x40ADA4A4), RoundedCornerShape(100.dp))
                                    .border(
                                        width = 1.dp,
                                        color = if (isFocused) Color(0xFF24A85D) else Color.Transparent,
                                        shape = RoundedCornerShape(100.dp)
                                    )
                            ) {
                                BasicTextField(
                                    value = state.blockValue,
                                    onValueChange = { value ->
                                        viewModel.updateBlockValue(value)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Transparent)
                                        .padding(horizontal = 20.dp, vertical = 16.dp)
                                        .focusRequester(focusRequester)
                                        .onFocusChanged { focusState ->
                                            isFocused = focusState.isFocused
                                        },
                                    textStyle = TextStyle(
                                        fontFamily = fzPoppins, fontSize = 16.sp, color = Color.Black
                                    ),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (state.blockValue.isEmpty()) {
                                                Text(
                                                    text = "Nhập",
                                                    style = TextStyle(
                                                        fontSize = 16.sp,
                                                        lineHeight = 24.sp,
                                                        fontFamily = fzPoppins,
                                                        fontWeight = FontWeight(400),
                                                        color = Color(0xFF333333)
                                                    )
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }
                        }


                    }
                    Spacer(modifier = Modifier.size(24.dp))
                    OutlinedCommonButton(
                        onClick = {
                            // Ẩn bàn phím trước khi thực hiện action
                            focusManager.clearFocus()
                            
                            when (page) {
                                Page.BLOCK_BY_SERIAL.value -> {
                                    viewModel.executeBlockBySerial()
                                }

                                Page.BLOCK_BY_COUNTRY.value -> {
                                    viewModel.executeBlockByCountry()
                                }

                                Page.BLOCK_BY_KEY_WORD.value -> {
                                    viewModel.executeBlockByKeyword()
                                }

                                else -> {
                                    // Xử lý cho các page khác
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(start = 20.dp, end = 20.dp),
                        shape = RoundedCornerShape(100.dp),
                        borderColor = Color.Transparent,
                        text = if (state.isLoading) "Đang xử lý..." else "Chặn",
                        enabled = when (page) {
                            Page.BLOCK_BY_SERIAL.value -> {
                                state.blockValue.isNotEmpty() && state.selectedMatchType.isNotEmpty() && !state.isLoading
                            }

                            Page.BLOCK_BY_COUNTRY.value -> {
                                state.selectedCountry != null && !state.isLoading
                            }

                            Page.BLOCK_BY_KEY_WORD.value -> {
                                state.blockValue.isNotEmpty() && !state.isLoading
                            }

                            else -> {
                                state.blockValue.isNotEmpty() && !state.isLoading
                            }
                        },
                        height = 56.dp,
                        buttonColor = Color(0xFF24A85D),
                        contentStyle = TextStyle(
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(600),
                            color = Color(0xFFFFFFFF),
                        )
                    )

                    // Hiển thị thông báo lỗi
                    state.error?.let { error ->
                        LaunchedEffect(error) {
                            // Có thể sử dụng Snackbar hoặc Toast
                            viewModel.clearError()
                        }
                    }

                    // Hiển thị thông báo thành công
                    state.success?.let { success ->
                        LaunchedEffect(success) {
                            // Có thể sử dụng Snackbar hoặc Toast
                            viewModel.clearSuccess()
                        }
                    }
                }
            }
        }
    }
}

