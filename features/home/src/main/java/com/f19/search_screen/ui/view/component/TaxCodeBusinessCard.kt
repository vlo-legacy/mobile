package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import fzPoppins

@Composable
fun TaxCodeBusinessCard(
    onDetail: (String) -> Unit, taxInfo: BusinessTaxInfoDomainEntity
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onDetail(taxInfo.taxNumber ?: "") }
    ) {

        InfoRowTaxCode(
            label = "Tên quốc tế:",
            value = taxInfo.businessName.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
            label = "Mã số thuế:",
            value = taxInfo.taxNumber.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
            label = "Người đại diện:",
            value = taxInfo.legalRepresentative.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
            label = "Ngày hoạt động:",
            value = taxInfo.createdAt.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
            label = "Ghi chú:",
            value = ""
        )
    }

}
