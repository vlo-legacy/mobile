package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.model.response.TaxInfo

@Composable
fun TaxCodeCard(
    onDetail: (String) -> Unit, bankAccount: TaxInfo
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .clickable { onDetail(bankAccount.taxNumber ?: "") }
    ) {
        // Header: tên
        Text(
            text = bankAccount.fullName.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Thông tin chi tiết
        InfoRowTaxCode(
            icon = Icons.Filled.Dashboard,
            label = "Mã số thuế cá nhân",
            value = bankAccount.taxNumber.toString()
        )
        Spacer(Modifier.height(12.dp))

        InfoRowTaxCode(
            icon = Icons.Filled.LocationOn,
            label = "Địa chỉ",
            value = bankAccount.address.toString()
        )
        Spacer(Modifier.height(12.dp))

        InfoRowTaxCode(
            icon = Icons.Filled.LocationOn,
            label = "Người đại diện",
            value = bankAccount.fullName.toString()
        )
        Spacer(Modifier.height(12.dp))

        InfoRowTaxCode(
            icon = Icons.Filled.LocationOn,
            label = "Ngày hoạt động",
            value = bankAccount.createdAt.toString()
        )
        Spacer(Modifier.height(12.dp))

        InfoRowTaxCode(
            icon = Icons.Filled.LocationOn,
            label = "Quản lý bởi",
            value = bankAccount.taxOffice.toString()
        )
        Spacer(Modifier.height(12.dp))

        InfoRowTaxCode(
            icon = Icons.Filled.LocationOn,
            label = "Tình trạng",
            value = bankAccount.status.toString()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Footer: lần cập nhật cuối
        Text(
            text = bankAccount.updatedAt.toString(),
            style = MaterialTheme.typography.bodySmall.copy(
                color = Color(0xFF888888),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        )
    }

}

@Composable
fun InfoRowTaxCode(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.Unspecified,        // giữ nguyên color trong SVG
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Normal,
                color      = Color(0xFF333333)
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color      = Color(0xFF212121)
            ),
            textAlign = TextAlign.End
        )
    }
}