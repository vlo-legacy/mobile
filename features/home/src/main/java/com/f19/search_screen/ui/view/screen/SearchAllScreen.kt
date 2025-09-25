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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.paging.compose.LazyPagingItems
import com.f19.designsystem.components.rememberDerivedState
import com.f19.model.message.ConversationDomainEntity
import com.f19.model.response.SearchHistoryItem
import com.f19.resource.R
import com.f19.search_screen.ui.state.SearchScreenState
import com.f19.search_screen.ui.view.SearchDetailInfo
import com.f19.search_screen.ui.view.component.ContactCard
import com.f19.search_screen.ui.view.component.NoSearchBox
import com.f19.search_screen.ui.view.component.NoSearchResultState
import com.f19.search_screen.ui.view.component.SearchHistoryCard
import com.f19.search_screen.ui.view.component.StkCard
import com.f19.search_screen.ui.view.component.TaxCodeBusinessCard
import com.f19.search_screen.ui.view.component.TaxCodeCard
import fzPoppins
import com.f19.l10n.R as stringR

@Composable
fun SearchAllScreen(
    state: SearchScreenState,
    paginatedConversation: LazyPagingItems<ConversationDomainEntity>,
    onDetailProfile: (SearchDetailInfo?) -> Unit,
    onDetailHotline: (SearchDetailInfo?) -> Unit = {},
    onDetailBank: (SearchDetailInfo?) -> Unit = {},
    onTaxPersonalHistoryDetail: (SearchHistoryItem?) -> Unit = {},
    onTaxBusinessHistoryDetail: (SearchHistoryItem?) -> Unit = {},
    onDetailToViewProfile: (String, String) -> Unit,
    navigateToChatScreen: (ConversationDomainEntity) -> Unit,
    onClickviewMoreSearchSmsResult: () -> Unit,
    onDetailTaxPersonal: (SearchDetailInfo?) -> Unit = {},
    onDetailTaxBusiness: (SearchDetailInfo?) -> Unit = {},
    onSearchVlo: () -> Unit,
    onDeleteHistoryClick: () -> Unit,
    onCall:(String) -> Unit,
) {
    val keyboardManager = LocalSoftwareKeyboardController.current
    val topConversationSearchResult = rememberDerivedState {
        paginatedConversation.itemSnapshotList.take(3).filterNotNull()
    }

    // Lấy string resources cho section headers
    val contactsSectionTitle = stringResource(com.f19.l10n.R.string.searchAllScreen_section_contacts)
    val smsSectionTitle = stringResource(com.f19.l10n.R.string.searchAllScreen_section_sms)
    val phoneNumberSectionTitle = stringResource(com.f19.l10n.R.string.searchAllScreen_section_phoneNumber)
    val hotlineSectionTitle = stringResource(com.f19.l10n.R.string.searchAllScreen_section_hotline)
    val bankAccountSectionTitle = stringResource(com.f19.l10n.R.string.searchAllScreen_section_bankAccount)
    val personalTaxIdSectionTitle = stringResource(com.f19.l10n.R.string.searchAllScreen_section_personalTaxId)
    val businessTaxIdSectionTitle = stringResource(com.f19.l10n.R.string.searchAllScreen_section_businessTaxId)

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
                                contentDescription = stringResource(com.f19.l10n.R.string.searchAllScreen_contentDescription_search),
                                tint = Color.Unspecified,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(com.f19.l10n.R.string.searchAllScreen_recentSearch_title),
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
                                stringResource(com.f19.l10n.R.string.searchAllScreen_history_phoneNumber), style = TextStyle(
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
                                stringResource(com.f19.l10n.R.string.searchAllScreen_history_hotline), style = TextStyle(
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
                                stringResource(com.f19.l10n.R.string.searchAllScreen_history_bankAccount), style = TextStyle(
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
                                stringResource(com.f19.l10n.R.string.searchAllScreen_history_personalTaxId), style = TextStyle(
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
                                stringResource(com.f19.l10n.R.string.searchAllScreen_history_businessTaxId), style = TextStyle(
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
                                text = stringResource(com.f19.l10n.R.string.searchAllScreen_deleteHistory),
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
                } else
                    NoSearchBox()
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    item {
                        Text(
                            text = stringResource(com.f19.l10n.R.string.searchAllScreen_vlo_title),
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
                                    onSearchVlo()
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_search_vlo),
                                    contentDescription = stringResource(com.f19.l10n.R.string.searchAllScreen_contentDescription_search),
                                    tint = Color.Unspecified,
                                )

                                Spacer(modifier = Modifier.width(18.dp))

                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                            append(stringResource(com.f19.l10n.R.string.searchAllScreen_searchVlo_prefix))
                                        }
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(500))) {
                                            append("\"${state.searchQuery}\"")
                                        }
                                        withStyle(style = SpanStyle(fontWeight = FontWeight(400))) {
                                            append(stringResource(com.f19.l10n.R.string.searchAllScreen_searchVlo_suffix))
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


                    if (state.matchingContacts.isEmpty()
                        && topConversationSearchResult.value.isEmpty()
                        && state.searchPhoneResults.isEmpty()
                        && state.searchHotlineResults.isEmpty()
                        && state.searchBankAccountResults.isEmpty()
                        && state.searchPersonalTaxResults.isEmpty()
                        && state.searchBusinessTaxResults.isEmpty()
                        && state.searchedSeg != null
                    ) item {
                        NoSearchResultState()
                    }


                    if (state.matchingContacts.isNotEmpty()) {
                        sectionHeader(contactsSectionTitle)
                        items(
                            items = state.matchingContacts,
                            key = { "contact_${it.id ?: it.hashCode()}" }
                        ) { contact ->
                            ContactCard(
                                contact = contact,
                                onDetailToViewProfile = { phone, contactId -> onDetailToViewProfile(phone, contactId) },
                                state.searchQuery,
                                onCall = onCall
                            )
                        }
                    }

                    // ===== SMS =====
                    if (paginatedConversation.itemCount > 0) {
                        sectionHeader(smsSectionTitle)
                        itemsIndexed(
                            items = topConversationSearchResult.value,
                            key = { _, it -> "sms_${it.threadId}" }
                        ) { index, result ->
                            MessageSearchResultItem(
                                result = result,
                                shouldShowDivider = topConversationSearchResult.value.size > 1 && index != 0,
                                searchQuery = state.searchQuery,
                                onItemClick = {
                                    navigateToChatScreen(result)
                                }
                            )
                        }
                        if (paginatedConversation.itemCount > 3)
                            item {
                                ViewMoreButton(onClick = onClickviewMoreSearchSmsResult)
                            }
                    }

                    if (state.searchPhoneResults.isNotEmpty()) {
                        sectionHeader(phoneNumberSectionTitle)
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
                        sectionHeader(hotlineSectionTitle)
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
                        sectionHeader(bankAccountSectionTitle)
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
                        sectionHeader(personalTaxIdSectionTitle)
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
                        sectionHeader(businessTaxIdSectionTitle)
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

@Composable
private fun ViewMoreButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(100.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0x0D000000),
            contentColor = Color(0xFF24A85D)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(stringR.string.searchScreen_searchAll_viewMore),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}