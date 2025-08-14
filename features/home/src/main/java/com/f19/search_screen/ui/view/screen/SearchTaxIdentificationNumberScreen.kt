package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.view.component.NoSearchBox
import com.f19.search_screen.ui.view.component.TaxCodeCard
import com.f19.search_screen.ui.view.component.SearchDetailInfo
import fzPoppins

@Composable
fun SearchTaxIdentificationNumberScreen(
    state: SearchScreenState,
    onDetail: (SearchDetailInfo?) -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column {
            when {
                state.searchQuery.isEmpty() -> {
                    if(state.businessTaxHistories.isNotEmpty()){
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
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.businessTaxHistories) { personalTax ->
                                SearchPersonalTaxCodeHistoryCard(
                                    onDetail = { detailInfo -> onDetail(detailInfo) },
                                    searchPersonalTaxCodeHistory = personalTax
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                    else{
                        Spacer(modifier = Modifier.height(30.dp))
                        NoSearchBox()
                    }
                }
                else -> {
                    if(state.searchBusinessTaxResults.isNotEmpty()){
                        Spacer(modifier = Modifier.height(20.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.searchBusinessTaxResults) { personalTax ->
                                TaxCodeCard(
                                    onDetail = { _ -> onDetail(SearchDetailInfo.TaxDetail(personalTax)) },
                                    bankAccount = personalTax
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}