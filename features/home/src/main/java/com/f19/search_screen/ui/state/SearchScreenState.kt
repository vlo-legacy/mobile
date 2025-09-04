package com.f19.search_screen.ui.state

import com.f19.call.model.contacts.Contact
import com.f19.chat.search_message.state.MessageSearchResult
import com.f19.model.response.BusinessTaxInfoDomainEntity
import com.f19.model.response.PersonalTaxInfoDomainEntity
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.model.response.SearchBusinessTaxDomainEntity
import com.f19.model.response.SearchHistoryItem
import com.f19.model.response.SearchHotlineDomainEntity
import com.f19.model.response.SearchPersonalTaxDomainEntity
import com.f19.model.response.SearchPhoneNumberDomainEntity

data class SearchScreenState(
    val searchQuery: String = "",
    val selectedSegment: Seg = Seg.ALL,
    val isLoading: Boolean = false,
    val hasReachedSearchLimit: Boolean = false,

    val searchPhoneResults: List<SearchPhoneNumberDomainEntity.PhoneNumberInfoDomainEntity> = emptyList(),
    val searchBankAccountResults: List<SearchBankAccountDomainEntity.BankAccountInfoDomainEntity> = emptyList(),
    val searchPersonalTaxResults: List<PersonalTaxInfoDomainEntity> = emptyList(),
    val searchBusinessTaxResults: List<BusinessTaxInfoDomainEntity> = emptyList(),
    val searchMessageResults: List<MessageSearchResult> = emptyList(),
    val searchHotlineResults: List<SearchHotlineDomainEntity.HotlineInfoDomainEntity> = emptyList(),

    val errorMessage: String? = null,
    val allContacts: List<Contact> = emptyList(),
    val matchingContacts: List<Contact> = emptyList(),

    // Search histories cho từng entityType
    val profileHistories: List<SearchHistoryItem> = emptyList(),
    val bankAccountHistories: List<SearchHistoryItem> = emptyList(),
    val personalTaxHistories: List<SearchHistoryItem> = emptyList(),
    val businessTaxHistories: List<SearchHistoryItem> = emptyList(),
    val hotlineHistories: List<SearchHistoryItem> = emptyList(),

    val showTaxSearchOptions: Boolean = true,
)

enum class Seg { ALL, PHONE_NUMBER, SMS, HOTLINE, STK, PERSONAL_TAX_IDENTIFICATION_NUMBER, BUSINESS_TAX_IDENTIFICATION_NUMBER }