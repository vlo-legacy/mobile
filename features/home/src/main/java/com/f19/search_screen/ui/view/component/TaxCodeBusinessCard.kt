package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.designsystem.components.MaxWidthBox
import com.f19.model.response.BusinessTaxInfoDomainEntity
import fzPoppins

@Composable
fun TaxCodeBusinessCard(
    onDetail: (String) -> Unit, taxInfo: BusinessTaxInfoDomainEntity,
) {
    MaxWidthBox(
        modifier = Modifier
            .height(48.dp)
            .clickable {
                onDetail(taxInfo.taxNumber)
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x1F31E82B)),
                contentAlignment = Alignment.Center
            ) {
//                if (searchPersonalTaxCodeHistory.avatar != null) {
//                    AsyncImage(
//                        model = searchPersonalTaxCodeHistory.avatar,
//                        contentDescription = "Avatar",
//                        modifier = Modifier
//                            .size(48.dp)
//                            .clip(CircleShape),
//                        contentScale = ContentScale.Crop
//                    )
//                } else {
                Text(
                    text = taxInfo.businessName.firstOrNull()?.toString() ?: "",
                    style = TextStyle(
                        fontSize = 22.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF529858),
                    )
                )
//                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = taxInfo.businessName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF131313),

                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = taxInfo.taxNumber,
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(400),
                        color = Color(0xFF595959),

                        )
                )
            }
        }
    }
}
