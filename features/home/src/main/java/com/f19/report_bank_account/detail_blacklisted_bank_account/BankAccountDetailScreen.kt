package com.f19.report_bank_account.detail_blacklisted_bank_account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.f19.call.extensions.openOnGoogleSearch
import com.f19.call.extensions.shareNativeModel
import com.f19.common.LocalBottomNavigationVisibility
import com.f19.designsystem.components.MaxSizeColumn
import com.f19.designsystem.components.MaxWidthBox
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.rememberDerivedState
import com.f19.model.common.onSuccess
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.resource.R
import java.util.Locale
import com.f19.l10n.R as stringR

@Composable
fun BankAccountDetailScreen(
    bankId: String,
    bankCode: String,
    accountNumber: String,
    onClickBack: () -> Unit,
    onClickListReport: (ReportedBankAccountDomainEntity) -> Unit,
    onClickReport: (ReportedBankAccountDomainEntity) -> Unit,
) {
    LocalBottomNavigationVisibility.current.value = false

    val context = LocalContext.current

    val viewModel =
        hiltViewModel<DetailBlacklistBankAccountViewModel, DetailBlacklistBankAccountViewModel.DetailBlacklistBankAccountViewModelFactory>(
            creationCallback = { factory ->
                factory.create(accountNumber = accountNumber, bankId = bankId, bankCode = bankCode)
            }
        )

    val reportCountState = viewModel.reportCountState.collectAsStateWithLifecycle()
    val bankAccountDetailState = viewModel.bankAccountDetailState.collectAsStateWithLifecycle()

    val countryName = rememberDerivedState {
        Locale("", bankAccountDetailState.value.dataOrNull?.countryCode ?: "").displayCountry
    }

    val onClickSearchOnWeb: () -> Unit = remember(bankAccountDetailState.value.dataOrNull?.accountName) {
        {
            bankAccountDetailState.value.dataOrNull?.accountName?.let {
                context.openOnGoogleSearch(it)
            }
        }
    }
    val onClickShare: () -> Unit = remember(bankAccountDetailState.value.dataOrNull) {
        {
            bankAccountDetailState.value.dataOrNull?.let {
                context.shareNativeModel(
                    title = context.getString(stringR.string.dbl_share_number_bank),
                    body = context.getString(
                        stringR.string.detailBlacklistBank_shareNumber_modalShare_body,
                        it.accountNumber,
                        it.accountName,
                        it.bankCode
                    )
                )
            }
        }
    }

    MaxSizeColumn(
        modifier = Modifier
            .background(Color.White)
            .safeDrawingPadding(),
    ) {
        MaxWidthBox {
            IconButton(onClick = onClickBack) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = stringResource(com.f19.l10n.R.string.bankAccountDetailScreen_contentDescription_back),
                    tint = Color.Black
                )
            }
        }

        MaxSizeColumn(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = bankAccountDetailState.value.dataOrNull?.bankImageUrl,
                contentDescription = stringResource(com.f19.l10n.R.string.bankAccountDetailScreen_contentDescription_bankLogo),
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Fit,
            )

            Spacer(modifier = Modifier.size(16.dp))

            Text(
                text = bankAccountDetailState.value.dataOrNull?.accountName ?: "",
                maxLines = 1,
                fontSize = 18.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF131313)
            )

            bankAccountDetailState.value.onSuccess { bankInfo ->
                if (bankInfo.verified) {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .background(
                                color = Color(0xFFFFEBEB),
                                shape = RoundedCornerShape(100.dp)
                            )
                            .padding(
                                vertical = 8.dp,
                                horizontal = 16.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_caution),
                            contentDescription = stringResource(com.f19.l10n.R.string.bankAccountDetailScreen_contentDescription_caution),
                            tint = Color.Unspecified,
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = stringResource(stringR.string.detailBlacklistBank_label_scam),
                            fontSize = 12.sp,
                            color = Color(0xFFD50010),
                        )
                    }
                }

                if (bankInfo.isReported.not()) {
                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            onClickReport(bankInfo)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        border = BorderStroke(1.dp, Color(0x1A000000)),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_report),
                            contentDescription = stringResource(com.f19.l10n.R.string.bankAccountDetailScreen_contentDescription_report),
                            tint = Color.Unspecified,
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = stringResource(stringR.string.dbl_report),
                        fontSize = 12.sp,
                        color = Color(0xFF131313),
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color(0x1A000000)
                )
            ) {
                InfoItem(
                    title = stringResource(stringR.string.dbl_account_holder),
                    value = bankAccountDetailState.value.dataOrNull?.accountName ?: "",
                    trailingContent = if (bankAccountDetailState.value.dataOrNull?.isReported == true && bankAccountDetailState.value.dataOrNull?.verified == false) {
                        {
                            Text(
                                text = stringResource(stringR.string.blackListBankAccount_label_pending),
                                fontSize = 9.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFFCB5D00),
                                modifier = Modifier
                                    .border(
                                        border = BorderStroke(0.5.dp, Color(0xFFCB5D00)),
                                        shape = RoundedCornerShape(100.dp)
                                    )
                                    .padding(horizontal = 6.dp)
                            )
                        }
                    } else null
                )

                HorizontalDivider(color = Color(0x0A000000))

                InfoItem(
                    title = stringResource(stringR.string.dbl_bank),
                    value = bankAccountDetailState.value.dataOrNull?.bankName ?: ""
                )

                HorizontalDivider(color = Color(0x0A000000))

                InfoItem(
                    title = stringResource(stringR.string.dbl_bank_number),
                    value = bankAccountDetailState.value.dataOrNull?.accountNumber ?: ""
                )

                HorizontalDivider(color = Color(0x0A000000))

                InfoItem(
                    title = stringResource(stringR.string.dbl_nation),
                    value = countryName.value
                )
            }

            reportCountState.value.onSuccess { reportCount ->
                if (reportCount.count > 0) {
                    Spacer(modifier = Modifier.size(8.dp))

                    Card(
                        onClick = {
                            bankAccountDetailState.value.dataOrNull?.let { onClickListReport(it) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Transparent
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = Color(0x1A000000)
                        )

                    ) {
                        MaxWidthRow(
                            modifier = Modifier
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(stringR.string.dbl_report),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = Color(0xFF595959)
                                )

                                Spacer(Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = reportCount.count.toString(),
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .background(
                                                color = Color(0xFFE23744),
                                                shape = RoundedCornerShape(100.dp)
                                            )
                                            .padding(horizontal = 10.dp)

                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text(
                                        text = stringResource(stringR.string.detailBlacklistBank_countReport),
                                        fontSize = 16.sp,
                                        lineHeight = 24.sp,
                                        color = Color(0xFF131313)
                                    )
                                }
                            }


                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_right),
                                contentDescription = stringResource(com.f19.l10n.R.string.bankAccountDetailScreen_contentDescription_chevronRight),
                                tint = Color.Unspecified
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color(0x1A000000)
                )

            ) {
                UtilItem(
                    title = stringResource(stringR.string.dbl_search_in_web),
                    iconLeft = R.drawable.ic_web_search,
                    onClick = onClickSearchOnWeb,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                )

                HorizontalDivider(color = Color(0x0A000000))

                UtilItem(
                    title = stringResource(stringR.string.dbl_share_number_bank),
                    iconLeft = R.drawable.ic_share,
                    onClick = onClickShare,
                    shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoItem(
    title: String,
    value: String,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    MaxWidthRow(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Color(0xFF595959)
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = value,
                maxLines = 1,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = Color(0xFF131313)
            )
        }

        trailingContent?.invoke()
    }
}

@Composable
private fun UtilItem(
    title: String,
    iconLeft: Int,
    onClick: () -> Unit,
    shape: Shape,
) {
    MaxWidthRow(
        modifier = Modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(all = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconLeft),
            contentDescription = stringResource(com.f19.l10n.R.string.bankAccountDetailScreen_contentDescription_icon),
            modifier = Modifier.size(20.dp),
            tint = Color.Black
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = Color(0xFF131313)
            )
        )

        Icon(
            painter = painterResource(id = R.drawable.ic_arrow_right),
            contentDescription = stringResource(com.f19.l10n.R.string.bankAccountDetailScreen_contentDescription_icon),
            modifier = Modifier.size(14.dp),
            tint = Color.Black
        )
    }
}
