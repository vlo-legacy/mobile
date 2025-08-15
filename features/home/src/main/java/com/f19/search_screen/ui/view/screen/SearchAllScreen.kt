package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f19.model.response.TaxSearchHistoryItem
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.view.SearchDetailInfo
import com.f19.search_screen.ui.view.component.ContactCard
import com.f19.search_screen.ui.view.component.SearchHistoryCard
import fzPoppins


@Composable
fun SearchAllScreen(
    state: SearchScreenState,
    onDetailProfile: (SearchDetailInfo?) -> Unit,
    onDetailHotline: (SearchDetailInfo?) -> Unit = {},
    onDetailBank: (SearchDetailInfo?) -> Unit = {},
    onTaxPersonalHistoryDetail:(TaxSearchHistoryItem?) -> Unit = {},
    onTaxBusinessHistoryDetail:(TaxSearchHistoryItem?) -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ){
        when {
            state.searchQuery.isEmpty() ->{
                if(state.profileHistories.isNotEmpty()||state.bankAccountHistories.isNotEmpty()||state.personalTaxHistories.isNotEmpty()||state.businessTaxHistories.isNotEmpty()||state.hotlineHistories.isNotEmpty()){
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
                        if(state.profileHistories.isNotEmpty()){
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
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
                        if(state.hotlineHistories.isNotEmpty()){
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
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
                        if(state.bankAccountHistories.isNotEmpty()){
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize(),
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
                        if(state.personalTaxHistories.isNotEmpty()){
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.personalTaxHistories) { personalTax ->
                                    SearchPersonalTaxCodeHistoryCard(
                                        onDetail = { detailInfo -> onTaxPersonalHistoryDetail(personalTax) },
                                        searchPersonalTaxCodeHistory = personalTax
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if(state.businessTaxHistories.isNotEmpty()){
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.businessTaxHistories) { personalTax ->
                                    SearchBusinessTaxCodeHistoryCard(
                                        onDetail = { detailInfo -> onTaxBusinessHistoryDetail(personalTax) },
                                        searchPersonalTaxCodeHistory = personalTax
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),  // tùy chỉnh padding phải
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
                                    .clickable { /* TODO: clear history */ }
                            )
                        }
                    }
                }
            }
            else -> {

            }
        }
    }
}