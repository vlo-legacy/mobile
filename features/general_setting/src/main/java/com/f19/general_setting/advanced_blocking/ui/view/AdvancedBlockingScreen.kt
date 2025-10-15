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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.snackbarhost.AppSnackbarViewModel
import com.f19.designsystem.components.button.OutlinedCommonButton
import com.f19.designsystem.components.loadingcard.LoadingOverlay
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.general_setting.advanced_blocking.ui.state.Page
import com.f19.general_setting.advanced_blocking.ui.view.widget.AdvanceInputField
import com.f19.general_setting.advanced_blocking.ui.viewmodel.AdvancedBlockingViewModel
import com.f19.local.model.BlockByCountryEntity
import com.f19.local.model.BlockBySerialEntity
import com.f19.model.SerialType
import com.f19.resource.R
import fzPoppins

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedBlockingScreen(
    page: String,
    onBackPress: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val viewModel = hiltViewModel<AdvancedBlockingViewModel>()
    val snackbarViewModel = hiltViewModel<AppSnackbarViewModel>()
    LaunchedEffect(page) {
        if (page == Page.BLOCK_BY_COUNTRY.value) {
            viewModel.loadCountries()
        }
    }
    val context = LocalContext.current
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
    var showUnblockSerialDialog by remember { mutableStateOf(false) }
    var showUnblockCountryDialog by remember { mutableStateOf(false) }

    val serialBlockOptions = listOf(
        stringResource(id = com.f19.l10n.R.string.serialBlockScreen_blockOption_startWith),
        stringResource(id = com.f19.l10n.R.string.serialBlockScreen_blockOption_endWith),
        stringResource(id = com.f19.l10n.R.string.serialBlockScreen_blockOption_contain),
    )

    val serialTypeMapping = remember {
        mapOf(
            serialBlockOptions[0] to SerialType.STARTS_WITH,
            serialBlockOptions[1] to SerialType.ENDS_WITH,
            serialBlockOptions[2] to SerialType.CONTAINS
        )
    }
    val displayTypeMapping = remember {
        mapOf(
            SerialType.STARTS_WITH.name to serialBlockOptions[0].lowercase(),
            SerialType.ENDS_WITH.name to serialBlockOptions[1].lowercase(),
            SerialType.CONTAINS.name to serialBlockOptions[2].lowercase()
        )
    }

    LaunchedEffect(successMessage) {
        successMessage?.let{
            snackbarViewModel.showError(context.getString(com.f19.l10n.R.string.blockManage_blockSuccessMsg))
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let { errMsg ->
            snackbarViewModel.showError(context.getString(com.f19.l10n.R.string.blockManage_blockFailedMsg))
            viewModel.clearMessage()
        }
    }

    if (showUnblockSerialDialog) {
        state.selectedBlockedSerial?.let {
            ConfirmUnblockDialog(
                onConfirmClick = {
                    viewModel.deleteBlockedSerial(it)
                    showUnblockSerialDialog = false
                },
                onDismissRequest = {
                    showUnblockSerialDialog = false
                },
                itemUnblockTitle = "${displayTypeMapping[it.serialType]} ${it.blockValue}",
            )
        }
    }
    if (showUnblockCountryDialog) {
        state.selectedBlockedCountry?.let {
            ConfirmUnblockDialog(
                onConfirmClick = {
                    viewModel.deleteBlockedCountry(it)
                    showUnblockCountryDialog = false
                },
                onDismissRequest = {
                    showUnblockCountryDialog = false
                },
                itemUnblockTitle = "${it.countryCode} ${it.phoneCode}"
            )
        }
    }

    LoadingOverlay(isLoading = state.isLoading, title = "Loading ...") {
        Scaffold(modifier = Modifier.outsideClickHideKeyboard()) { padding ->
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
                                    onBackPress()
                                },
                            painter = painterResource(id = R.drawable.ic_close),
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.size(16.dp))
                        Text(
                            text = when (page) {
                                Page.BLOCK_BY_SERIAL.value -> stringResource(id = com.f19.l10n.R.string.serialBlockScreen_title)
                                Page.BLOCK_BY_COUNTRY.value -> stringResource(id = com.f19.l10n.R.string.countryBlockScreen_title)
                                else -> stringResource(id = com.f19.l10n.R.string.serialBlockScreen_title)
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
                                hint = stringResource(id = com.f19.l10n.R.string.serialBlockScreen_blockOptionPlaceholder),
                                value = state.selectedOption,
                                rightIconResId = R.drawable.ic_drop_down,
                                getDropdownData = {
                                    serialBlockOptions
                                },
                                onDropdownSelect = { selected ->
                                    val serialType = serialTypeMapping[selected]
                                    serialType?.let {
                                        viewModel.updateSelectedMatchType(serialType, selected)
                                    }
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
                                        if (value.all { it.isDigit() }) {
                                            viewModel.updateBlockValue(value)
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Transparent)
                                        .padding(horizontal = 20.dp, vertical = 16.dp)
                                        .focusRequester(focusRequester)
                                        .onFocusChanged { focusState ->
                                            isFocused = focusState.isFocused
                                        },
                                    textStyle = TextStyle(
                                        fontFamily = fzPoppins,
                                        fontSize = 16.sp,
                                        color = Color.Black
                                    ),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            if (state.blockValue.isEmpty()) {
                                                Text(
                                                    text = stringResource(id = com.f19.l10n.R.string.advancedBlockScreen_inputBlockHint),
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
                                hint = stringResource(id = com.f19.l10n.R.string.countryBlockScreen_blockOptionPlaceholder),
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
                    }
                    Spacer(modifier = Modifier.size(24.dp))
                    OutlinedCommonButton(
                        onClick = {
                            focusManager.clearFocus()

                            when (page) {
                                Page.BLOCK_BY_SERIAL.value -> {
                                    viewModel.executeBlockBySerial()
                                }

                                Page.BLOCK_BY_COUNTRY.value -> {
                                    viewModel.executeBlockByCountry()
                                }

                                else -> {
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(start = 20.dp, end = 20.dp),
                        shape = RoundedCornerShape(100.dp),
                        borderColor = Color.Transparent,
                        text = stringResource(id = com.f19.l10n.R.string.advancedBlockScreen_blockButton),
                        enabled = when (page) {
                            Page.BLOCK_BY_SERIAL.value -> {
                                state.blockValue.isNotEmpty() && state.selectedOption.isNotEmpty() && !state.isLoading
                            }

                            Page.BLOCK_BY_COUNTRY.value -> {
                                state.selectedCountry != null && !state.isLoading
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

                    state.error?.let { error ->
                        LaunchedEffect(error) {
                            viewModel.clearError()
                        }
                    }

                    state.success?.let { success ->
                        LaunchedEffect(success) {
                            viewModel.clearSuccess()
                        }
                    }

                    Spacer(modifier = Modifier.size(24.dp))

                    when (page) {
                        Page.BLOCK_BY_SERIAL.value -> {
                            if (state.blockedSerials.isNotEmpty()) {
                                AdvancedBlockCardForSerial(
                                    state.blockedSerials,
                                ) { blockedSerial ->
                                    viewModel.updateSelectedBlockedSerial(blockedSerial)
                                    showUnblockSerialDialog = true
                                }
                            }
                        }

                        Page.BLOCK_BY_COUNTRY.value -> {
                            if (state.blockedCountries.isNotEmpty()) {
                                AdvancedBlockCardForCountry(
                                    state.blockedCountries
                                ) { blockedCountry ->
                                    viewModel.updateSelectedBlockedCountry(blockedCountry)
                                    showUnblockCountryDialog = true
                                }
                            }
                        }

                        else -> {
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun ConfirmUnblockDialog(
    onDismissRequest: () -> Unit,
    itemUnblockTitle: String,
    onConfirmClick: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = stringResource(id = com.f19.l10n.R.string.advancedBlockScreen_confirmUnblockDialog_title),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333),
                )
            )
        },
        text = {
            Text(
                text = stringResource(
                    id = com.f19.l10n.R.string.advancedBlockScreen_confirmUnblockDialog_subtitle,
                    itemUnblockTitle
                ),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontFamily = fzPoppins,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF666666),
                )
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmClick
            ) {
                Text(
                    stringResource(id = com.f19.l10n.R.string.advancedBlockScreen_confirmUnblockDialog_confirmButton),
                    color = Color(0xFFE53E3E),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight.Medium,
                    )
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismissRequest
            ) {
                Text(
                    stringResource(id = com.f19.l10n.R.string.advancedBlockScreen_confirmUnblockDialog_cancelButton),
                    color = Color(0xFF666666),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight.Medium,
                    )
                )
            }
        }
    )
}

