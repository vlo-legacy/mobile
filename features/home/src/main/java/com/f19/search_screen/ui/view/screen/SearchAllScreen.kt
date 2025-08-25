package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.model.response.TaxSearchHistoryItem
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.view.SearchDetailInfo
import com.f19.search_screen.ui.view.component.ContactCard
import com.f19.search_screen.ui.view.component.SearchHistoryCard
import com.f19.search_screen.ui.view.component.StkCard
import com.f19.search_screen.ui.view.component.TaxCodeBusinessCard
import com.f19.search_screen.ui.view.component.TaxCodeCard
import fzPoppins


@Composable
fun SearchAllScreen(
    state: SearchScreenState,
    onDetailProfile: (SearchDetailInfo?) -> Unit,
    onDetailHotline: (SearchDetailInfo?) -> Unit = {},
    onDetailBank: (SearchDetailInfo?) -> Unit = {},
    onTaxPersonalHistoryDetail: (TaxSearchHistoryItem?) -> Unit = {},
    onTaxBusinessHistoryDetail: (TaxSearchHistoryItem?) -> Unit = {},
    onDetailToViewProfile: (String) -> Unit,
    onDetailSms: (Long) -> Unit = {},
    onDetailTaxPersonal: (SearchDetailInfo?) -> Unit = {},
    onDetailTaxBusiness: (SearchDetailInfo?) -> Unit = {},
    onSearchVlo: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.searchQuery.isEmpty() -> {
                if (state.profileHistories.isNotEmpty() || state.bankAccountHistories.isNotEmpty() || state.personalTaxHistories.isNotEmpty() || state.businessTaxHistories.isNotEmpty() || state.hotlineHistories.isNotEmpty()) {
                    Column {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_history),
                                contentDescription = "Search",
                                tint = Color.Unspecified,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Tìm kiếm gần đây",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0x99333333),

                                    textAlign = TextAlign.Center,
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        if (state.profileHistories.isNotEmpty()) {
                            Text(
                                "Số điện thoại", style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0x99333333),

                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                items(state.profileHistories) { profileHistory ->
                                    SearchHistoryCard(
                                        searchHistory = profileHistory,
                                        onDetail = { detailInfo -> onDetailProfile(detailInfo) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (state.hotlineHistories.isNotEmpty()) {
                            Text(
                                "Số hotline", style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0x99333333),

                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                items(state.hotlineHistories) { hotlineHistories ->
                                    SearchHistoryCard(
                                        searchHistory = hotlineHistories,
                                        onDetail = { detailInfo -> onDetailHotline(detailInfo) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (state.bankAccountHistories.isNotEmpty()) {
                            Text(
                                "Số TK ngân hàng", style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0x99333333),

                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.bankAccountHistories) { searchBankAccount ->
                                    StkCardHistory(
                                        onDetail = { detailInfo -> onDetailBank(detailInfo) },
                                        bankAccount = searchBankAccount
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (state.personalTaxHistories.isNotEmpty()) {
                            Text(
                                "MST cá nhân", style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0x99333333),

                                    textAlign = TextAlign.Center,
                                )
                            )
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.personalTaxHistories) { personalTax ->
                                    SearchPersonalTaxCodeHistoryCard(
                                        onDetail = { detailInfo ->
                                            onTaxPersonalHistoryDetail(
                                                personalTax
                                            )
                                        },
                                        searchPersonalTaxCodeHistory = personalTax
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (state.businessTaxHistories.isNotEmpty()) {
                            Text(
                                "MST doanh nghiệp", style = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0x99333333),

                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.businessTaxHistories) { personalTax ->
                                    SearchBusinessTaxCodeHistoryCard(
                                        onDetail = { detailInfo ->
                                            onTaxBusinessHistoryDetail(
                                                personalTax
                                            )
                                        },
                                        searchPersonalTaxCodeHistory = personalTax
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Xóa lịch sử tìm kiếm",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF24A85D),
                                    textAlign = TextAlign.Right,
                                ),
                                modifier = Modifier
                                    .clickable {
                                        // Xử lý xóa lịch sử tìm kiếm
                                    }
                            )
                        }
                    }
                }
            }

            else -> {
//                Column {
//                    Spacer(modifier = Modifier.height(16.dp))
//                    Text(
//                        text = "VLO",
//                        style = TextStyle(
//                            fontSize = 14.sp,
//                            lineHeight = 24.sp,
//                            fontFamily = fzPoppins,
//                            fontWeight = FontWeight(400),
//                            color = Color(0xFFA1A1A1),
//                        )
//                    )
//
//                    Spacer(modifier = Modifier.height(8.dp))
//
//                    Box(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(56.dp)
//                            .clip(RoundedCornerShape(100.dp))
//                            .background(Color(0xFFD0FECF))
//                            .clickable {
////                                onSearchPhone()
//                            }
//                            .padding(horizontal = 16.dp),
//                        contentAlignment = Alignment.CenterStart
//                    ) {
//                        Row(
//                            verticalAlignment = Alignment.CenterVertically
//                        ) {
//                            Icon(
//                                painter = painterResource(id = R.drawable.ic_search_vlo),
//                                contentDescription = "Search",
//                                tint = Color.Unspecified,
//                            )
//
//                            Spacer(modifier = Modifier.width(18.dp))
//
//                            Text(
//                                text = buildAnnotatedString {
//                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
//                                        append("Tìm kiếm ")
//                                    }
//                                    withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
//                                        append("\"${state.searchQuery}\"")
//                                    }
//                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
//                                        append(" trên VLO")
//                                    }
//                                },
//                                style = TextStyle(
//                                    fontSize = 14.sp,
//                                    fontFamily = fzPoppins,
//                                    color = Color(0xFF15603E),
//                                )
//                            )
//                        }
//                    }
//
//                    if (state.matchingContacts.isNotEmpty()) {
//                        Text(
//                            text = "Danh bạ",
//                            style = TextStyle(
//                                fontSize = 14.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xFFA1A1A1),
//                            )
//                        )
//
//                        Spacer(modifier = Modifier.height(6.dp))
//
//                        LazyColumn(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .wrapContentHeight(),
//                            verticalArrangement = Arrangement.spacedBy(16.dp)
//                        ) {
//                            items(state.matchingContacts) { contact ->
//                                ContactCard(
//                                    contact = contact,
//                                    onDetailToViewProfile = { phoneNumber ->
//                                        onDetailToViewProfile(
//                                            phoneNumber
//                                        )
//                                    },
//                                    state.searchQuery
//                                )
//                            }
//                        }
//                    }
//                    if (state.searchMessageResults.isNotEmpty()) {
//                        Text(
//                            text = "SMS",
//                            style = TextStyle(
//                                fontSize = 14.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xFFA1A1A1),
//                            )
//                        )
//                        Spacer(modifier = Modifier.height(6.dp))
//                        LazyColumn(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .wrapContentHeight(),
//                            contentPadding = PaddingValues(vertical = 10.dp),
//                            verticalArrangement = Arrangement.spacedBy(10.dp)
//                        ) {
//                            items(state.searchMessageResults) { result ->
//                                MessageSearchResultItem(
//                                    result = result,
//                                    searchQuery = state.searchQuery,
//                                    onItemClick = {
//                                        onDetailSms(result.threadId)
//                                    }
//                                )
//                            }
//                        }
//                    }
//                    if (state.searchHotlineResults.isNotEmpty()) {
//                        Text(
//                            text = "Hotline",
//                            style = TextStyle(
//                                fontSize = 14.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xFFA1A1A1),
//                            )
//                        )
//                        Spacer(modifier = Modifier.height(6.dp))
//                        LazyColumn(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .wrapContentHeight(),
//                            contentPadding = PaddingValues(vertical = 10.dp),
//                            verticalArrangement = Arrangement.spacedBy(10.dp)
//                        ) {
//                            items(state.searchHotlineResults) { hotline ->
//                                HotlineSearchResultItem(
//                                    hotline = hotline,
//                                    onItemClick = {
//                                        onDetailHotline(SearchDetailInfo.HotlineDetail(hotline))
//                                    }
//                                )
//                            }
//                        }
//                    }
//                    if (state.searchBankAccountResults.isNotEmpty()) {
//                        Text(
//                            text = "STK Bank",
//                            style = TextStyle(
//                                fontSize = 14.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xFFA1A1A1),
//                            )
//                        )
//                        Spacer(modifier = Modifier.height(6.dp))
//                        LazyColumn(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .wrapContentHeight(),
//                            verticalArrangement = Arrangement.spacedBy(10.dp)
//                        ) {
//                            items(state.searchBankAccountResults) { searchBankAccount ->
//                                StkCard(
//                                    onDetail = { _ ->
//                                        onDetailBank(
//                                            SearchDetailInfo.BankAccountDetail(
//                                                searchBankAccount
//                                            )
//                                        )
//                                    },
//                                    bankAccount = searchBankAccount
//                                )
//                            }
//                        }
//                    }
//                    if (state.searchPersonalTaxResults.isNotEmpty()) {
//                        Text(
//                            text = "MST cá nhân",
//                            style = TextStyle(
//                                fontSize = 14.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xFFA1A1A1),
//                            )
//                        )
//                        Spacer(modifier = Modifier.height(6.dp))
//                        LazyColumn(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .wrapContentHeight(),
//                            verticalArrangement = Arrangement.spacedBy(10.dp)
//                        ) {
//                            items(state.searchPersonalTaxResults) { personalTax ->
//                                TaxCodeCard(
//                                    onDetail = { _ ->
//                                        onDetailTaxPersonal(
//                                            SearchDetailInfo.TaxDetail(
//                                                personalTax
//                                            )
//                                        )
//                                    },
//                                    taxInfo = personalTax
//                                )
//                            }
//                        }
//                    }
//                    if (state.searchBusinessTaxResults.isNotEmpty()) {
//                        Text(
//                            text = "MST doanh nghiệp",
//                            style = TextStyle(
//                                fontSize = 14.sp,
//                                lineHeight = 24.sp,
//                                fontFamily = fzPoppins,
//                                fontWeight = FontWeight(400),
//                                color = Color(0xFFA1A1A1),
//                            )
//                        )
//                        Spacer(modifier = Modifier.height(6.dp))
//                        LazyColumn(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .wrapContentHeight(),
//                            verticalArrangement = Arrangement.spacedBy(10.dp)
//                        ) {
//                            items(state.searchBusinessTaxResults) { businessTax ->
//                                TaxCodeBusinessCard(
//                                    onDetail = { _ ->
//                                        onDetailTaxBusiness(
//                                            SearchDetailInfo.BusinessTaxDetail(
//                                                businessTax
//                                            )
//                                        )
//                                    },
//                                    taxInfo = businessTax
//                                )
//                            }
//                        }
//                    }
//                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    item {
                        Text(
                            text = "VLO",
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFFA1A1A1)
                            ),
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color(0xFFD0FECF))
                                .clickable(onClick = onSearchVlo)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_search_vlo),
                                    contentDescription = "Search",
                                    tint = Color.Unspecified,
                                )

                                Spacer(modifier = Modifier.width(18.dp))

                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                            append("Tìm kiếm ")
                                        }
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
                                            append("\"${state.searchQuery}\"")
                                        }
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                            append(" trên VLO")
                                        }
                                    },
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        fontFamily = fzPoppins,
                                        color = Color(0xFF15603E),
                                    )
                                )
                            }
                        }
                    }


                    if (state.matchingContacts.isNotEmpty()) {
                        sectionHeader("Danh bạ")
                        items(
                            items = state.matchingContacts,
                            key = { "contact_${it.id ?: it.hashCode()}" }
                        ) { contact ->
                            ContactCard(
                                contact = contact,
                                onDetailToViewProfile = { phone -> onDetailToViewProfile(phone) },
                                state.searchQuery
                            )
                        }
                    }

                    // ===== SMS =====
                    if (state.searchMessageResults.isNotEmpty()) {
                        sectionHeader("SMS")
                        items(
                            items = state.searchMessageResults,
                            key = { "sms_${it.messageId}_${it.threadId}" }
                        ) { result ->
                            MessageSearchResultItem(
                                result = result,
                                searchQuery = state.searchQuery,
                                onItemClick = { onDetailSms(result.threadId) }
                            )
                        }
                    }

                    if (state.searchPhoneResults.isNotEmpty()) {
                        sectionHeader("Số điện thoại")
                        items(
                            items = state.searchPhoneResults,
                            key = { "phone_${it.user_id ?: it.hashCode()}" }
                        ) { phone ->
                            PhoneResultCard(
                                phoneInfo = phone,
                                onDetail = { detailInfo -> onDetailProfile(detailInfo) }
                            )
                        }
                    }

                    if (state.searchHotlineResults.isNotEmpty()) {
                        sectionHeader("Hotline")
                        items(
                            items = state.searchHotlineResults,
                            key = { "hotline_${it.user_id ?: it.hashCode()}" }
                        ) { hotline ->
                            HotlineSearchResultItem(
                                hotline = hotline,
                                onItemClick = {
                                    onDetailHotline(SearchDetailInfo.HotlineDetail(hotline))
                                }
                            )
                        }
                    }

                    if (state.searchBankAccountResults.isNotEmpty()) {
                        sectionHeader("STK Bank")
                        items(
                            items = state.searchBankAccountResults,
                            key = { "bank_${it.bank_account_id ?: it.hashCode()}" }
                        ) { bank ->
                            StkCard(
                                onDetail = { onDetailBank(SearchDetailInfo.BankAccountDetail(bank)) },
                                bankAccount = bank
                            )
                        }
                    }

                    // ===== MST cá nhân =====
                    if (state.searchPersonalTaxResults.isNotEmpty()) {
                        sectionHeader("MST cá nhân")
                        items(
                            items = state.searchPersonalTaxResults,
                            key = { "personal_tax_${it.id ?: it.hashCode()}" }
                        ) { tax ->
                            TaxCodeCard(
                                onDetail = { onDetailTaxPersonal(SearchDetailInfo.TaxDetail(tax)) },
                                taxInfo = tax
                            )
                        }
                    }

                    // ===== MST doanh nghiệp =====
                    if (state.searchBusinessTaxResults.isNotEmpty()) {
                        sectionHeader("MST doanh nghiệp")
                        items(
                            items = state.searchBusinessTaxResults,
                            key = { "business_tax_${it.id ?: it.hashCode()}" }
                        ) { biz ->
                            TaxCodeBusinessCard(
                                onDetail = {
                                    onDetailTaxBusiness(
                                        SearchDetailInfo.BusinessTaxDetail(
                                            biz
                                        )
                                    )
                                },
                                taxInfo = biz
                            )
                        }
                    }

                    // Có thể thêm footer/spacer nếu cần
                    item { Spacer(Modifier.height(12.dp)) }
                }

            }
        }
    }
}

private fun LazyListScope.sectionHeader(title: String) {
    item {
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = TextStyle(
                fontSize = 14.sp,
                lineHeight = 24.sp,
                fontFamily = fzPoppins,
                fontWeight = FontWeight(400),
                color = Color(0xFFA1A1A1)
            ),
        )
        Spacer(Modifier.height(6.dp))
    }
}