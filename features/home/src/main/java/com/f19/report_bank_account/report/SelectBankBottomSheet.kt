package com.f19.report_bank_account.report

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.f19.designsystem.components.MaxWidthRow
import com.f19.designsystem.components.sheet.CustomBottomSheet
import com.f19.model.response.BankInfoDomainEntity
import com.f19.l10n.R as L10nR
import com.f19.resource.R as ResourceR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectBankBottomSheet(
    modalSheetState: SheetState,
    isShowBottomSheet: Boolean,
    queryString: String,
    onSelectBank: (bank: BankInfoDomainEntity) -> Unit,
    onSearchBank: (String) -> Unit,
    bankList: List<BankInfoDomainEntity>,
    onDismiss: () -> Unit,
) {
    CustomBottomSheet(
        modalSheetState = modalSheetState,
        isShowBottomSheet = isShowBottomSheet,
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            placeholder = {
                Text(
                    text = stringResource(id = L10nR.string.reportBankAccount_selectBankBottomSheet_searchBar_hint),
                    fontSize = 16.sp,
                )
            },
            value = queryString,
            onValueChange = onSearchBank,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            singleLine = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = ResourceR.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
            },
            trailingIcon = {
                if (queryString.isNotEmpty()) {
                    IconButton(onClick = { onSearchBank("") }) {
                        Icon(
                            imageVector = ImageVector.vectorResource(id = ResourceR.drawable.ic_clear_text),
                            contentDescription = "",
                            tint = Color.Unspecified
                        )
                    }
                }
            },
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF24A85D),
                unfocusedBorderColor = Color(0x0A000000)
            )
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(bankList.size) { index ->
                bankList[index].let { bank ->
                    BankItem(
                        bank = bank,
                        shouldShowDivider = index < bankList.size - 1,
                        onSelectBank = {
                            onSelectBank(bank)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BankItem(
    bank: BankInfoDomainEntity,
    shouldShowDivider: Boolean,
    onSelectBank: () -> Unit,
) {
    MaxWidthRow(
        modifier = Modifier
            .clickable(onClick = onSelectBank)
            .drawWithContent {
                drawContent()
                if (shouldShowDivider) {
                    val strokeWidth = 1.dp.toPx()
                    val y = size.height - strokeWidth / 2
                    drawLine(
                        color = Color(0x0A000000),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidth
                    )
                }
            }
            .padding(bottom = 16.dp),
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
                model = bank.imageUrl,
                contentDescription = "",
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
            )
        }

        Spacer(Modifier.width(16.dp))

        Text(
            text = bank.name,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF131313)
        )
    }
}