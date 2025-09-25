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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.f19.model.response.SearchPhoneNumberDomainEntity
import com.f19.resource.R
import com.f19.search_screen.ui.event.SearchScreenEvent
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.view.SearchDetailInfo
import com.f19.search_screen.ui.view.component.ContactCard
import com.f19.search_screen.ui.view.component.NoSearchBox
import com.f19.search_screen.ui.view.component.NoSearchResultState
import com.f19.search_screen.ui.view.component.SearchHistoryCard
import fzPoppins


@Composable
fun SearchPhoneScreen(
    state: SearchScreenState,
    onSearchPhone: () -> Unit,
    onDeleteHistoryClick: () -> Unit,
    onDetail: (SearchDetailInfo?) -> Unit,
    onDetailToViewProfile: (String, String) -> Unit,
    onCall : (String) -> Unit,
) {
    val keyboardManager = LocalSoftwareKeyboardController.current
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.searchQuery.isEmpty() -> {
                if (state.profileHistories.isNotEmpty()) {
                    Column {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_search_history),
                                contentDescription = stringResource(com.f19.l10n.R.string.searchPhoneScreen_contentDescription_search),
                                tint = Color.Unspecified,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(com.f19.l10n.R.string.searchPhoneScreen_recentSearch_title),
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
                                .fillMaxWidth()
                                .wrapContentHeight(),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            items(state.profileHistories) { profileHistory ->
                                SearchHistoryCard(
                                    searchHistory = profileHistory,
                                    onDetail = { detailInfo -> onDetail(detailInfo) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),  // tùy chỉnh padding phải
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = stringResource(com.f19.l10n.R.string.searchPhoneScreen_deleteHistory),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontFamily = fzPoppins,
                                    fontWeight = FontWeight(400),
                                    color = Color(0xFF24A85D),

                                    textAlign = TextAlign.Right,
                                ),
                                modifier = Modifier
                                    .clickable(onClick = onDeleteHistoryClick)
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.padding(vertical = 30.dp)) {
                        NoSearchBox()
                    }
                }
            }

            else -> {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Hiển thị Search Button hoặc Search Results
                    if (state.searchPhoneResults.isEmpty() && !state.isLoading) {
                        // Search Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color(0xFFD0FECF))
                                .clickable {
                                    keyboardManager?.hide()
                                    onSearchPhone()
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_search_vlo),
                                    contentDescription = stringResource(com.f19.l10n.R.string.searchPhoneScreen_contentDescription_search),
                                    tint = Color.Unspecified,
                                )

                                Spacer(modifier = Modifier.width(18.dp))

                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                            append(stringResource(com.f19.l10n.R.string.searchPhoneScreen_searchVlo_prefix))
                                        }
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
                                            append("\"${state.searchQuery}\"")
                                        }
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                            append(stringResource(com.f19.l10n.R.string.searchPhoneScreen_searchVlo_suffix))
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

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (state.matchingContacts.isEmpty() && state.searchPhoneResults.isEmpty()){
                            item {
                                NoSearchResultState()
                            }
                        }
                        if (state.matchingContacts.isNotEmpty()) item {
                            Column {
                                Text(
                                    text = stringResource(com.f19.l10n.R.string.searchPhoneScreen_section_contacts),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFFA1A1A1),
                                    )
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }

                        items(state.matchingContacts) { contact ->
                            ContactCard(
                                contact = contact,
                                onDetailToViewProfile = { phoneNumber, contactId -> onDetailToViewProfile(phoneNumber, contactId) },
                                state.searchQuery,
                                onCall = onCall
                            )
                        }

                        if (state.searchPhoneResults.isNotEmpty()) item {
                            Column {
                                Text(
                                    text = stringResource(com.f19.l10n.R.string.searchPhoneScreen_section_vlo),
                                    style = TextStyle(
                                        fontSize = 14.sp,
                                        lineHeight = 24.sp,
                                        fontFamily = fzPoppins,
                                        fontWeight = FontWeight(400),
                                        color = Color(0xFFA1A1A1),
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                            }
                        }

                        items(state.searchPhoneResults) { phoneInfo ->
                            PhoneResultCard(
                                phoneInfo = phoneInfo,
                                onDetail = { _ -> onDetail(SearchDetailInfo.PhoneNumberDetail(phoneInfo)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhoneResultCard(
    phoneInfo: SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity,
    onDetail: (SearchDetailInfo) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clickable {
                onDetail(SearchDetailInfo.PhoneNumberDetail(phoneInfo))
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
                Text(
                    text = phoneInfo.name.take(1),
                    style = TextStyle(
                        fontSize = 22.sp,
                        lineHeight = 16.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF529858),

                        )
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Name and Phone
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = phoneInfo.name,
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = fzPoppins,
                        fontWeight = FontWeight(500),
                        color = Color(0xFF131313),

                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (phoneInfo.number.isNotEmpty()) {
                    Text(
                        text = phoneInfo.number,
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

            if (phoneInfo.number.isNotEmpty()) {
                IconButton(
                    onClick = {

                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.icon_call_search_phone),
                        contentDescription = stringResource(com.f19.l10n.R.string.searchPhoneScreen_contentDescription_call),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }
    }
}