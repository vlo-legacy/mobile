package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.stringResource
import com.f19.search_screen.ui.state.Seg
import fzPoppins

@Composable
fun SegmentChips(
    selectedSegment: Seg,
    onSegmentSelected: (Seg) -> Unit,
    modifier: Modifier = Modifier,
    showTaxSearchOptions: Boolean = true,
) {
    // Lấy string resources bên ngoài remember
    val allText = stringResource(com.f19.l10n.R.string.segmentChips_all)
    val phoneNumberText = stringResource(com.f19.l10n.R.string.segmentChips_phoneNumber)
    val smsText = stringResource(com.f19.l10n.R.string.segmentChips_sms)
    val hotlineText = stringResource(com.f19.l10n.R.string.segmentChips_hotline)
    val bankAccountText = stringResource(com.f19.l10n.R.string.segmentChips_bankAccount)
    val personalTaxIdText = stringResource(com.f19.l10n.R.string.segmentChips_personalTaxId)
    val businessTaxIdText = stringResource(com.f19.l10n.R.string.segmentChips_businessTaxId)

    val segments = remember(showTaxSearchOptions, allText, phoneNumberText, smsText, hotlineText, bankAccountText, personalTaxIdText, businessTaxIdText) {
        buildList {
            add(Seg.ALL to allText)
            add(Seg.PHONE_NUMBER to phoneNumberText)
            add(Seg.SMS to smsText)
            add(Seg.HOTLINE to hotlineText)
            add(Seg.STK to bankAccountText)
            if (showTaxSearchOptions) {
                add(Seg.PERSONAL_TAX_IDENTIFICATION_NUMBER to personalTaxIdText)
                add(Seg.BUSINESS_TAX_IDENTIFICATION_NUMBER to businessTaxIdText)
            }
        }
    }

    LazyRow(
        modifier = modifier.height(32.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(items = segments) { (seg, label) ->
            val isSelected = seg == selectedSegment
            FilterChip(
                modifier = Modifier.height(32.dp),
                selected = isSelected,
                onClick = { onSegmentSelected(seg) },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight.W400,
                            color = if (isSelected) Color.White else Color(0xFF212121)
                        )
                    )
                },
                border = null,
                shape = RoundedCornerShape(100.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor=Color(0xFFeeefee),
                    selectedContainerColor = Color(0xFF24A85D),
                    disabledContainerColor = Color(0xFFeeefee),
                )
            )
        }
    }
}
