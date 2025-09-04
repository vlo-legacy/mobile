package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SearchPersonalTaxDomainEntity
import fzPoppins

@Composable
fun TaxCodeCard(
    onDetail: (String) -> Unit, taxInfo: PersonalTaxInfoDomainEntity
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onDetail(taxInfo.taxNumber ?: "") }
    ) {

        InfoRowTaxCode(
//            icon = Icons.Filled.Dashboard,
            label = "Họ tên:",
            value = taxInfo.fullName.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        // Thông tin chi tiết
        InfoRowTaxCode(
//            icon = Icons.Filled.Dashboard,
            label = "Mã số thuế cá nhân:",
            value = taxInfo.taxNumber.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
//            icon = Icons.Filled.LocationOn,
            label = "Cơ quan thuế:",
            value = taxInfo.taxOffice.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
//            icon = Icons.Filled.LocationOn,
            label = "Số CMND/ CCCD:",
            value = taxInfo.identityNumber.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )

        InfoRowTaxCode(
//            icon = Icons.Filled.LocationOn,
            label = "Ngày thay đổi thông\ntin gần nhất:",
            value = taxInfo.updatedAt.toString()
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
//            icon = Icons.Filled.LocationOn,
            label = "Ghi chú:",
            value = ""
        )
        HorizontalDivider(
            color = Color(0xfff5f5f5)
        )
        InfoRowTaxCode(
//            icon = Icons.Filled.LocationOn,
            label = "Tình trạng",
            value = taxInfo.status.toString()
        )
    }

}
