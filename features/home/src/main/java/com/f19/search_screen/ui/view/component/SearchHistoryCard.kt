package com.f19.search_screen.ui.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.SearchHistoryItem
import com.f19.model.response.getPhoneNumberMetadata
import com.f19.model.response.BankAccountInfo
import com.f19.model.response.BusinessTaxInfo
import com.f19.model.response.TaxInfo
import com.f19.model.response.HotlineInfo
import com.f19.model.response.SearchBusinessTaxResponse
import com.f19.model.response.getBankAccountMetadata
import com.f19.model.response.getBusinessTaxMetadata
import com.f19.model.response.getPersonalTaxMetadata
import com.f19.model.response.getHotlineMetadata
import fzPoppins

/**
 * Sealed class đại diện cho tất cả các loại thông tin có thể được truyền qua onDetail
 */
sealed class SearchDetailInfo {
    data class PhoneNumberDetail(val info: PhoneNumberInfo?) : SearchDetailInfo()
    data class BankAccountDetail(val info: BankAccountInfo?) : SearchDetailInfo()
    data class TaxDetail(val info: TaxInfo?) : SearchDetailInfo()
    data class BusinessTaxDetail(val info: BusinessTaxInfo?) : SearchDetailInfo()
    data class HotlineDetail(val info: HotlineInfo?) : SearchDetailInfo()
}

@Composable
fun SearchHistoryCard(
    searchHistory: SearchHistoryItem, 
    onDetail: (SearchDetailInfo?) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp).clickable{
                // Lấy thông tin chi tiết từ metadata dựa trên entityType
                val detailInfo = when (searchHistory.entityType) {
                    "profile" -> {
                        val phoneInfo = searchHistory.getPhoneNumberMetadata()
                        phoneInfo?.data?.let { SearchDetailInfo.PhoneNumberDetail(it) }

                    }
                    "bankAccount" -> {
                        val bankInfo = searchHistory.getBankAccountMetadata()
                        bankInfo?.data?.let { SearchDetailInfo.BankAccountDetail(it) }
                    }
                    "personalTaxProfile" -> {
                        val taxInfo = searchHistory.getPersonalTaxMetadata()
                        taxInfo?.data?.let { SearchDetailInfo.TaxDetail(it) }
                    }
                    "hotline" -> {
                        val hotlineInfo = searchHistory.getHotlineMetadata()
                        hotlineInfo?.data?.let { SearchDetailInfo.HotlineDetail(it) }
                    }
                    "businessTaxProfile" -> {
                        val businessTaxInfo = searchHistory.getBusinessTaxMetadata()
                        businessTaxInfo?.data?.let { SearchDetailInfo.BusinessTaxDetail(it) }
                    }
                    else -> null
                }
                onDetail(detailInfo)
            },
    ){
        Row(
            modifier = Modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ){
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x1F31E82B)),
                contentAlignment = Alignment.Center
            ) {
                if (searchHistory.avatar != null) {
                    AsyncImage(
                        model = searchHistory.avatar,
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = searchHistory.name?.firstOrNull()?.toString() ?: "",
                        style = TextStyle(
                            fontSize = 22.sp,
                            lineHeight = 16.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF529858),
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = searchHistory.name.toString(),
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
                    text = searchHistory.number.toString(),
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