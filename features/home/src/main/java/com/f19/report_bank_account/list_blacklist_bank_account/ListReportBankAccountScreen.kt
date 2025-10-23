package com.f19.report_bank_account.list_blacklist_bank_account

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.extensions.safeCollectFlow
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.pull_refresh.CustomPullToRefreshBox
import com.f19.designsystem.components.rememberDerivedState
import com.f19.designsystem.extensions.outsideClickHideKeyboard
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.resource.R
import fzPoppins
import com.f19.l10n.R as L10nR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListBlacklistBankAccountScreen(
    onBackPressed: () -> Unit,
    navigateToCreateReport: () -> Unit,
    navigateToBlacklistBankAccountDetail: (ReportedBankAccountDomainEntity) -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val lifecycleOwner = LocalLifecycleOwner.current

    val viewModel = hiltViewModel<ListBlacklistBankAccountViewModel>()
    val uiModel = viewModel.uiModel.collectAsStateWithLifecycle()
    val reportedBankAccountPaginated =
        viewModel.reportedBankAccountPaginated.collectAsLazyPagingItems()

    val isRefreshing =
        rememberDerivedState { reportedBankAccountPaginated.loadState.refresh is LoadState.Loading }
    val isEmpty = rememberDerivedState {
        reportedBankAccountPaginated.itemCount == 0 && isRefreshing.value.not()
    }

    LaunchedEffect(Unit) {
        lifecycleOwner.safeCollectFlow(BlacklistBankEventBus.events) {
            when (it) {
                is BlacklistBankEvent.RefreshBlacklistBank -> {
                    reportedBankAccountPaginated.refresh()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackPressed,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = "Back",
                        tint = Color(0xFF000000)
                    )
                }
                if (!(isEmpty.value)){
                    IconButton(
                        onClick = navigateToCreateReport,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add),
                            contentDescription = "Add",
                            tint = Color.Unspecified
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        CustomPullToRefreshBox(
            isRefreshing = isRefreshing.value,
            onRefresh = { reportedBankAccountPaginated.refresh() },
            modifier = Modifier
                .outsideClickHideKeyboard()
                .padding(innerPadding)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
                if (isEmpty.value) {
                    item {
                        EmptyReportedBankAccountBackground(onClickCTA = navigateToCreateReport)
                    }
                } else {
                    item {
                        Text(
                            text = stringResource(id = L10nR.string.contactScreen_reportBank_title),
                            style = TextStyle(
                                fontSize = 20.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color(0xFF000000),
                            ),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    item {
                        OutlinedTextField(
                            value = uiModel.value.queryString,
                            onValueChange = viewModel::onSearchQueryChange,
                            singleLine = true,
                            placeholder = {
                                Text(
                                    maxLines = 1,
                                    text = stringResource(id = L10nR.string.contactScreen_searchBank_textHint),
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0x66000000),

                                        )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_search),
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            trailingIcon = {
                                if (uiModel.value.queryString.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            viewModel.onSearchQueryChange("")
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_clear_text),
                                            contentDescription = "Clear",
                                            tint = Color.Unspecified,
                                        )
                                    }
                                }
                            },

                            shape = RoundedCornerShape(100.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF24A85D),
                                unfocusedBorderColor = Color(0x0A000000),
                            )
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    items(
                        count = reportedBankAccountPaginated.itemCount,
                        key = reportedBankAccountPaginated.itemKey { it.id }
                    ) { index ->
                        val shouldShowDivider = rememberDerivedState(index) {
                            reportedBankAccountPaginated.itemCount > 1 && index != 0
                        }
                        reportedBankAccountPaginated[index]?.let { bankAccount ->
                            BankAccountItem(
                                bankAccount = bankAccount,
                                shouldShowDivider = shouldShowDivider.value,
                                onClick = {
                                    navigateToBlacklistBankAccountDetail(bankAccount)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyReportedBankAccountBackground(onClickCTA: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(78.dp))
        Image(
            painter = painterResource(id = R.drawable.empty_blacklist),
            contentDescription = "",
        )

        Spacer(modifier = Modifier.height(44.dp))

        Text(
            text = stringResource(id = L10nR.string.contactScreen_reportBankFilter_emptyStateTitle),
            style = TextStyle(
                fontSize = 18.75.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(600),
                color = Color(0xFF4A4A4A),
                textAlign = TextAlign.Center,
            )
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = stringResource(id = L10nR.string.contactScreen_reportBankFilter_emptyStateSubtitle),
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFF9E9E9E),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onClickCTA,
            contentPadding = PaddingValues(vertical = 16.dp, horizontal = 25.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF24A85D),
                contentColor = Color.White,
            ),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_add2),
                contentDescription = "",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = stringResource(L10nR.string.contactScreen_reportBankFilter_emptyState_cta),
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun BankAccountItem(
    bankAccount: ReportedBankAccountDomainEntity,
    shouldShowDivider: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        ),
        shape = RectangleShape
    ) {
        if (shouldShowDivider)
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .border(
                        1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = bankAccount.bankImageUrl,
                    contentDescription = "",
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(0.7f)
            ) {
                Text(
                    text = bankAccount.accountName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 24.sp,
                    color = Color(0xCC000000),
                    fontFamily = fzPoppins,
                    maxLines = 1,
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${bankAccount.bankCode} • ${bankAccount.accountNumber}",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontFamily = fzPoppins,
                    color = Color(0x66000000)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .run {
                        if (bankAccount.verified) {
                            background(Color(0xFFFFEBEB), RoundedCornerShape(20.dp))
                        } else {
                            border(0.5.dp, Color(0xFFCB5D00), RoundedCornerShape(20.dp))
                        }
                    }
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = stringResource(
                        id = if (bankAccount.verified) {
                            L10nR.string.contactScreen_reportBankStatus_approved
                        } else {
                            L10nR.string.contactScreen_reportBankStatus_pending
                        }
                    ),
                    color = if (bankAccount.verified) Color(0xFFD50010) else Color(0xFFCB5D00),
                    fontSize = 9.sp,
                    fontWeight = FontWeight(if (bankAccount.verified) 500 else 400)
                )
            }
        }
    }
}
