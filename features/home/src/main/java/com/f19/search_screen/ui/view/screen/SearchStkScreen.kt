package com.f19.search_screen.ui.view.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.f19.model.response.SearchHistoryItem
import com.f19.model.response.getBankAccountMetadata
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.state.Seg
import com.f19.search_screen.ui.view.SearchDetailInfo
import com.f19.search_screen.ui.view.component.NoSearchBox
import com.f19.search_screen.ui.view.component.NoSearchResultState
import com.f19.search_screen.ui.view.component.StkCard
import fzPoppins

@Composable
fun SearchStkScreen(
    state: SearchScreenState,
    onSearchStk: () -> Unit,
    onDetail: (SearchDetailInfo?) -> Unit = {},
) {
    val keyboardManager = LocalSoftwareKeyboardController.current
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column {
            when {
                state.searchQuery.isEmpty() -> {
                    if (state.bankAccountHistories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_history),
                                contentDescription = stringResource(com.f19.l10n.R.string.searchStkScreen_contentDescription_search),
                                tint = Color.Unspecified,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(com.f19.l10n.R.string.searchStkScreen_recentSearch_title),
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
                            items(state.bankAccountHistories) { searchBankAccount ->
                                StkCardHistory(
                                    onDetail = onDetail,
                                    bankAccount = searchBankAccount
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(30.dp))
                        NoSearchBox()
                    }
                }

                else -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(com.f19.l10n.R.string.searchStkScreen_vlo_title),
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
                            .clickable {
                                keyboardManager?.hide()
                                onSearchStk()
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_vlo),
                                contentDescription = stringResource(com.f19.l10n.R.string.searchStkScreen_contentDescription_search),
                                tint = Color.Unspecified,
                            )

                            Spacer(modifier = Modifier.width(18.dp))

                            Text(
                                text = buildAnnotatedString {
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append(stringResource(com.f19.l10n.R.string.searchStkScreen_searchVlo_prefix))
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
                                        append("\"${state.searchQuery}\"")
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append(stringResource(com.f19.l10n.R.string.searchStkScreen_searchVlo_suffix))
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
                    if (state.searchBankAccountResults.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.searchBankAccountResults) { searchBankAccount ->
                                StkCard(
                                    onDetail = { _ -> onDetail(SearchDetailInfo.BankAccountDetail(searchBankAccount)) },
                                    bankAccount = searchBankAccount
                                )
                            }
                        }
                    } else if (state.searchedSeg == Seg.STK) NoSearchResultState()
                }
            }
        }
    }
}


@Composable
fun StkCardHistory(onDetail: (SearchDetailInfo?) -> Unit, bankAccount: SearchHistoryItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable {
                // Lấy BankAccountInfo từ metadata
                val bankInfo = bankAccount.getBankAccountMetadata()
                bankInfo?.let {
                    onDetail(SearchDetailInfo.BankAccountDetail(bankInfo.data))
                }
            },
    ) {
        Column {
            Row() {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(bankAccount.getBankAccountMetadata()?.data?.bank_image_url)
                        .crossfade(true)
                        .build(),
                    contentDescription = stringResource(com.f19.l10n.R.string.searchStkScreen_contentDescription_bank),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column() {
                    Text(
                        text = bankAccount.name.toString(),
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
                        text = "${bankAccount.number}",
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
            Spacer(modifier = Modifier.weight(1f))
            Divider(
                color = Color(0xFFF6F5F5),
                thickness = 1.dp,
            )
        }
    }
}