package com.f19.general_setting.edit_black_list_account_number.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import android.widget.Toast
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.designsystem.components.button.GradientButton
import com.f19.designsystem.components.textfield.FTextField
import com.f19.designsystem.constants.AppConstants.BackEndProfileAvaUrl
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.general_setting.edit_black_list_account_number.ui.event.EditBlackListEvent
import com.f19.general_setting.edit_black_list_account_number.ui.viewmodel.EditBlackListViewModel
import com.f19.model.response.BankInfo
import com.f19.model.response.BankInfoDomainEntity
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBlackListScreen(
    navController: NavController,
    viewModel: EditBlackListViewModel = hiltViewModel(),
    id: String,
    bankCode: String,
    accountName: String,
    accountNumber: String,
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // TextField Controllers (tương tự Flutter)
    var accountNumberController by remember { mutableStateOf(TextFieldValue("")) }
    var accountNameController by remember { mutableStateOf(TextFieldValue("")) }

    // Khởi tạo controllers từ state hiện tại
    LaunchedEffect(state.accountNumber, state.accountName) {
        accountNumberController = TextFieldValue(state.accountNumber ?: "")
        accountNameController = TextFieldValue(state.accountName ?: "")
    }

    Scaffold(
        modifier = Modifier.outsideClickHideKeyboard(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = com.f19.l10n.R.string.dbl_edit_blacklist_account),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333),
                            fontFamily = fzPoppins,
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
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
                text = stringResource(id = com.f19.l10n.R.string.abl_choose_bank),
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
                text = stringResource(id = com.f19.l10n.R.string.abl_account_number),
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
                value = accountNumberController.text,
                onValueChange = { 
                    accountNumberController = accountNumberController.copy(text = it)
                },
                placeholder = stringResource(id = com.f19.l10n.R.string.abl_account_number),
                keyboardType = KeyboardType.Number
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(id = com.f19.l10n.R.string.abl_name_account),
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
                value = accountNameController.text,
                onValueChange = { 
                    accountNameController = accountNameController.copy(text = it)
                },
                placeholder = stringResource(id = com.f19.l10n.R.string.abl_name_account),
                keyboardType = KeyboardType.Text
            )
            Spacer(modifier = Modifier.weight(1f))
            GradientButton(
                text = stringResource(id = com.f19.l10n.R.string.abl_save),
                gradient = Brush.horizontalGradient(
                    listOf(Color(0xFF24A85D), Color(0xFF24A85D))
                ),
                onClick = { 
                    // Kiểm tra validation trước khi cập nhật
                    if (accountNumberController.text.isBlank() || accountNameController.text.isBlank()) {
                        Toast.makeText(
                            context,
                            context.getString(com.f19.l10n.R.string.mp_enter_full_information),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    
                    // Cập nhật tất cả giá trị từ controller vào ViewModel trước khi submit
                    viewModel.onEvent(EditBlackListEvent.UpdateAccountNumber(accountNumberController.text))
                    viewModel.onEvent(EditBlackListEvent.UpdateAccountName(accountNameController.text))
                    
                    // Sau đó mới submit
                    viewModel.onEvent(EditBlackListEvent.Submit(id), navController)
                },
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankDropdown(
    banks: List<BankInfoDomainEntity>,
    selectedBankCode: String?,
    onBankSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedBank = banks.find { it.code == selectedBankCode }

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
                            .data("${BackEndProfileAvaUrl}${bank.imageUrl}")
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
                                            .data("${BackEndProfileAvaUrl}${bank.imageUrl}")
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