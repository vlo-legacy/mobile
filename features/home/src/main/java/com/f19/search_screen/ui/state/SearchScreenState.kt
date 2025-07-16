package com.f19.search_screen.ui.state

import com.f19.call.model.contacts.Contact
import com.f19.model.response.PhoneNumberInfo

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
    var selectedSegment: Seg = Seg.ALL,
    val isLoading: Boolean = false,
    val searchResults: List<PhoneNumberInfo> = emptyList(),
    val errorMessage: String? = null,
    val allContacts: ArrayList<Contact> = arrayListOf(),
    val matchingContacts: List<Contact> = arrayListOf()
)

enum class Seg { ALL, PHONE_NUMBER, SMS,HOTLINE,STK , PERSONAL_TAX_IDENTIFICATION_NUMBER,BUSINESS_TAX_IDENTIFICATION_NUMBER}