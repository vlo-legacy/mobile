package com.f19.report_bank_account.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.f19.call.extensions.showToast
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.extensions.safeCollectFlow
import com.f19.designsystem.components.MaxSizeBox
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.rememberState
import com.f19.designsystem.extensions.consumeTaps
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.model.common.onError
import com.f19.model.common.onLoading
import com.f19.model.common.onSuccess
import com.f19.resource.R
import com.f19.l10n.R as stringR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportBankScreen(
    prefillBankId: String,
    prefillAccountNumber: String,
    prefillAccountName: String,
    navigateBack: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusManager = LocalFocusManager.current

    val viewModel = hiltViewModel<ReportBankAccountViewModel, ReportBankAccountViewModel.ReportBankAccountViewModelFactory>(
        creationCallback = { factory ->
            factory.create(accountName = prefillAccountName, accountNumber = prefillAccountNumber, bankId = prefillBankId)
        }
    )

    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    val listBankState by viewModel.listBankState.collectAsStateWithLifecycle()
    val filterBankQueryString by viewModel.bankQueryString.collectAsStateWithLifecycle()

    val isShowSelectBankBottomSheet = rememberState { false }
    val selectBankBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isLoading = rememberState { true }

    LaunchedEffect(Unit) {
        lifecycleOwner.safeCollectFlow(viewModel.reportBankState) {
            it
                .onLoading {
                    isLoading.value = true
                }
                .onSuccess {
                    context.showToast(
                        message = context.getString(stringR.string.reportBankAccount_successToast)
                    )
                    isLoading.value = true
                    navigateBack()
                }
                .onError {
                    isLoading.value = false
                    context.showToast(
                        message = context.getString(stringR.string.all_toast_unexpectedError)
                    )
                }
        }

        lifecycleOwner.safeCollectFlow(viewModel.listBankState) {
            it
                .onLoading {
                    isLoading.value = true
                }
                .onSuccess {
                    isLoading.value = false
                }
                .onError {
                    isLoading.value = false
                    context.showToast(
                        message = context.getString(stringR.string.all_toast_unexpectedError)
                    )
                }
        }
    }

    SelectBankBottomSheet(
        modalSheetState = selectBankBottomSheetState,
        isShowBottomSheet = isShowSelectBankBottomSheet.value,
        queryString = filterBankQueryString,
        onSelectBank = viewModel::onSelectBank,
        onSearchBank = viewModel::onBankQueryChange,
        bankList = listBankState.dataOrNull?.content.orEmpty(),
        onDismiss = {
            viewModel.onBankQueryChange("")
            focusManager.clearFocus()
            isShowSelectBankBottomSheet.value = false
        }
    )

    MaxSizeColumn(
        modifier = Modifier
            .outsideClickHideKeyboard()
            .background(Color.White)
            .safeDrawingPadding(),
    ) {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(stringR.string.reportBankAccount_topBarTitle),
                    color = Color(0xFF131313),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            },
            navigationIcon = {
                IconButton(onClick = navigateBack) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_back),
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        HorizontalDivider(color = Color(0x0A000000))

        MaxSizeColumn(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(
                    vertical = 16.dp,
                    horizontal = 20.dp
                )
        ) {
            InputField(
                label = stringResource(stringR.string.reportBankAccount_selectBankField_label),
                value = uiModel.selectedBank.name,
                hint = stringResource(stringR.string.reportBankAccount_selectBankField_hint),
                onValueChange = {},
                enabled = uiModel.isDataPrefilled.not(),
                readOnly = true,
                modifier = Modifier.onFocusChanged { focusState ->
                    if (focusState.isFocused && uiModel.isDataPrefilled.not()) {
                        isShowSelectBankBottomSheet.value = true
                    }
                },
                leadingContent = if (uiModel.selectedBank.imageUrl.isNotBlank()) {
                    {
                        AsyncImage(
                            model = uiModel.selectedBank.imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                } else null
            )

            Spacer(Modifier.height(24.dp))

            InputField(
                label = stringResource(stringR.string.reportBankAccount_accountNumberField_label),
                value = uiModel.accountNumber,
                hint = stringResource(stringR.string.reportBankAccount_accountNumberField_hint),
                onValueChange = viewModel::onAccountNumberChange,
                enabled = uiModel.isDataPrefilled.not(),
                keyboardType = KeyboardType.NumberPassword,
            )

            Spacer(Modifier.height(24.dp))

            InputField(
                label = stringResource(stringR.string.reportBankAccount_accountHolderField_label),
                value = uiModel.accountName,
                hint = stringResource(stringR.string.reportBankAccount_accountHolderField_hint),
                onValueChange = viewModel::onAccountNameChange,
                enabled = uiModel.isDataPrefilled.not()
            )

            Spacer(Modifier.height(24.dp))

            InputField(
                label = stringResource(stringR.string.reportBankAccount_reasonField_label),
                value = uiModel.reportReason,
                hint = stringResource(stringR.string.reportBankAccount_reasonField_hint),
                onValueChange = viewModel::onReportReasonChange,
                minLines = 5,
                singleLine = false,
                shape = RoundedCornerShape(16.dp),
                imeAction = ImeAction.Done
            )
        }
        Button(
            onClick = viewModel::reportBank,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE23744),
                contentColor = Color.White,
                disabledContainerColor = Color(0x33E23744),
                disabledContentColor = Color.White
            ),
            enabled = uiModel.isEnabledReportButton
        ) {
            Text(
                text = stringResource(stringR.string.reportBankAccount_submitButton),
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }

    if (isLoading.value) {
        MaxSizeBox(
            modifier = Modifier
                .consumeTaps()
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
private fun ColumnScope.InputField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    hint: String,
    onValueChange: (String) -> Unit,
    shape: Shape = RoundedCornerShape(100.dp),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Unspecified,
    imeAction: ImeAction = ImeAction.Next,
    minLines: Int = 1,
    leadingContent: @Composable (() -> Unit)? = null,
) {
    Text(
        text = buildAnnotatedString {
            append(label)
            withStyle(
                style = SpanStyle(color = Color(0xFFE23744))
            ) {
                append(" *")
            }
        },
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = Color(0xFF595959),
    )

    Spacer(Modifier.height(12.dp))

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(text = hint)
        },
        enabled = enabled,
        readOnly = readOnly,
        modifier = modifier.fillMaxWidth(),
        minLines = minLines,
        singleLine = singleLine,
        shape = shape,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
        ),
        leadingIcon = leadingContent,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF24A85D),
            unfocusedBorderColor = Color(0x0A000000),
            disabledBorderColor = Color(0x0A000000),
            focusedContainerColor = Color(0xFFF2F3F5),
            unfocusedContainerColor = Color(0xFFF2F3F5),
            disabledContainerColor = Color(0xFFF2F3F5),
            focusedTextColor = Color(0xFF131313),
            unfocusedTextColor = Color(0xFF131313),
            disabledTextColor = Color(0xFFA1A1A1),
            focusedPlaceholderColor = Color(0xFFA1A1A1),
            unfocusedPlaceholderColor = Color(0xFFA1A1A1),
            disabledPlaceholderColor = Color(0xFFA1A1A1),
        )
    )
}
