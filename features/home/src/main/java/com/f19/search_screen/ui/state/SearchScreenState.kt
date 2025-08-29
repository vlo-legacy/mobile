package com.f19.search_screen.ui.state

import com.f19.call.model.contacts.Contact
import com.f19.model.response.BankAccountInfo
import com.f19.model.response.TaxInfo
import com.f19.model.response.PhoneNumberInfo
import com.f19.model.response.HotlineInfo
import com.f19.model.response.SearchHistoryItem
import com.f19.chat.search_message.state.MessageSearchResult
import com.f19.model.response.BusinessTaxInfo
import com.f19.model.response.TaxSearchHistoryItem
import com.f19.model.response.TaxSearchHistoryResponse

data class SearchScreenState (
    val searchQuery: String = "",
    val suggestions: List<String> = listOf(
        "Tất cả",
        "Số điện thoại",
        "Tin nhắn SMS",
        "Hotline",
        "STK",
        "MST Cá Nhân",
        "MST C.Ty",
    ),
    val selectedSuggestionIdx: Int = 1,
    val selectedSegment: Seg = Seg.ALL,
    val isLoading: Boolean = false,
    val failure: Boolean = false,
    val hasReachedSearchLimit: Boolean = false,

    val searchPhoneResults: List<PhoneNumberInfo> = emptyList(),
    val searchBankAccountResults: List<BankAccountInfo> = emptyList(),
    val searchPersonalTaxResults: List<TaxInfo> = emptyList(),
    val searchBusinessTaxResults: List<BusinessTaxInfo> = emptyList(),
    val searchMessageResults: List<MessageSearchResult> = emptyList(),
    val searchHotlineResults: List<HotlineInfo> = emptyList(),

    val errorMessage: String? = null,
    val allContacts: List<Contact> = emptyList(),
    val matchingContacts: List<Contact> = emptyList(),
    
    // Search histories cho từng entityType
    val profileHistories: List<SearchHistoryItem> = emptyList(),
    val bankAccountHistories: List<SearchHistoryItem> = emptyList(),
    val personalTaxHistories: List<TaxSearchHistoryItem> = emptyList(),
    val businessTaxHistories: List<TaxSearchHistoryItem> = emptyList(),
    val hotlineHistories: List<SearchHistoryItem> = emptyList(),
    
    val showTaxSearchOptions: Boolean = true,
)

enum class Seg { ALL, PHONE_NUMBER, SMS,HOTLINE,STK , PERSONAL_TAX_IDENTIFICATION_NUMBER,BUSINESS_TAX_IDENTIFICATION_NUMBER}