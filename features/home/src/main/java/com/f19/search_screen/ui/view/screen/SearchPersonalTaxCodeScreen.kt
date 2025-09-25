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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.f19.model.response.SearchHistoryItem
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.state.Seg
import com.f19.search_screen.ui.view.SearchDetailInfo
import com.f19.search_screen.ui.view.component.NoSearchBox
import com.f19.search_screen.ui.view.component.NoSearchResultState
import com.f19.search_screen.ui.view.component.TaxCodeCard
import fzPoppins

@Composable
fun SearchPersonalTaxCodeScreen(
    state: SearchScreenState,
    onDetail: (SearchDetailInfo?) -> Unit = {},
    onHistoryDetail: (SearchHistoryItem?) -> Unit = {},
    onSearchPersonalTaxCode: () -> Unit,
) {
    val keyboardManager = LocalSoftwareKeyboardController.current
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column {
            when {
                state.searchQuery.isEmpty() -> {
                    if (state.personalTaxHistories.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_history),
                                contentDescription = stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_contentDescription_search),
                                tint = Color.Unspecified,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_recentSearch_title),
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
                            items(state.personalTaxHistories) { personalTax ->
                                SearchPersonalTaxCodeHistoryCard(
                                    onDetail = { detailInfo -> onHistoryDetail(personalTax) },
                                    searchPersonalTaxCodeHistory = personalTax
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    } else {
                        Spacer(modifier = Modifier.height(30.dp))
                        NoSearchBox()
                    }
                }

                else -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_vlo_title),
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
                                onSearchPersonalTaxCode()
                            }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_vlo),
                                contentDescription = stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_contentDescription_search),
                                tint = Color.Unspecified,
                            )

                            Spacer(modifier = Modifier.width(18.dp))

                            Text(
                                text = buildAnnotatedString {
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append(stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_searchVlo_prefix))
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
                                        append("\"${state.searchQuery}\"")
                                    }
                                    withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                        append(stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_searchVlo_suffix))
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
                    if (state.searchPersonalTaxResults.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_searchResults, state.searchQuery),
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF131313),

                                textAlign = TextAlign.Start,
                            )
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.searchPersonalTaxResults) { personalTax ->
                                TaxCodeCard(
                                    onDetail = { _ -> onDetail(SearchDetailInfo.TaxDetail(personalTax)) },
                                    taxInfo = personalTax
                                )
                            }
                        }
                    } else if (state.searchedSeg == Seg.PERSONAL_TAX_IDENTIFICATION_NUMBER) NoSearchResultState()
                }
            }
        }
    }
}

@Composable
fun SearchPersonalTaxCodeHistoryCard(searchPersonalTaxCodeHistory: SearchHistoryItem, onDetail: (SearchHistoryItem?) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable {
                onDetail(searchPersonalTaxCodeHistory)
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
                if (searchPersonalTaxCodeHistory.avatar != null) {
                    AsyncImage(
                        model = searchPersonalTaxCodeHistory.avatar,
                        contentDescription = stringResource(com.f19.l10n.R.string.searchPersonalTaxCodeScreen_contentDescription_avatar),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = searchPersonalTaxCodeHistory.name?.firstOrNull()?.toString() ?: "",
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
                    text = searchPersonalTaxCodeHistory.name.toString(),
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
                    text = searchPersonalTaxCodeHistory.number.toString(),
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