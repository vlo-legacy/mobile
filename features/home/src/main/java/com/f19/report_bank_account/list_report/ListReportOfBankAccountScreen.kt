package com.f19.report_bank_account.list_report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.common.utils.formatDateTime
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthColumn
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.pull_refresh.CustomPullToRefreshBox
import com.f19.designsystem.components.rememberDerivedState
import com.f19.resource.R
import com.f19.l10n.R as stringR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListReportOfBankAccountScreen(
    bankId: String,
    accountNumber: String,
    onClickBack: () -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val context = LocalContext.current

    val viewModel = hiltViewModel<ListReportOfBankAccountViewModel, ListReportOfBankAccountViewModel.ListReportOfBankAccountViewModelFactory>(
        creationCallback = { factory ->
            factory.create(accountNumber = accountNumber, bankId = bankId)
        }
    )
    val reportPaginated = viewModel.reportPaginated.collectAsLazyPagingItems()
    val isRefreshing = rememberDerivedState { reportPaginated.loadState.refresh is LoadState.Loading }

    CustomPullToRefreshBox(
        modifier = Modifier.fillMaxSize(),
        isRefreshing = isRefreshing.value,
        onRefresh = {
            reportPaginated.refresh()
        }
    ) {
        MaxSizeColumn(
            modifier = Modifier
                .background(Color.White)
                .safeDrawingPadding(),
        ) {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(stringR.string.listReportOfBankAccount_topBarTitle),
                        color = Color(0xFF131313),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClickBack) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back),
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    count = reportPaginated.itemCount,
                    key = reportPaginated.itemKey { it.userIdReported }
                ) { index ->
                    reportPaginated[index]?.let {
                        val formattedTime = remember(it.createdAt) {
                            formatDateTime(
                                context = context,
                                input = it.createdAt
                            )
                        }
                        MaxWidthRow {
                            AsyncImage(
                                model = it.avatar,
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Fit,
                                placeholder = painterResource(R.drawable.avatar_placeholder),
                                error = painterResource(R.drawable.avatar_placeholder),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(Modifier.width(16.dp))

                            MaxWidthColumn {
                                MaxWidthRow {
                                    Text(
                                        text = it.fullName,
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        color = Color(0xFF131313),
                                        modifier = Modifier.weight(1f)
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text(
                                        text = formattedTime,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = Color(0xCC000000),
                                    )
                                }

                                Spacer(Modifier.size(8.dp))

                                Text(
                                    text = it.description,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = Color(0xCC000000),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}