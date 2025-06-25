package com.f19.phone.ui.state

import com.f19.call.model.CallLogItem
import com.f19.call.model.RecentCall
import com.f19.call.model.contacts.Contact

enum class Seg { ALL, BLOCKED, FAVORITE }

data class PhoneScreenState(
//    val phoneNumber: String = "",
//    val countryCode: String = "+84",
//    val countryFlagRes: Int = R.drawable.vn,
//    val selectedCountryData: CountryData = CountryData(R.drawable.vn, "Việt Nam", "+84"),
//    val isContinueEnabled: Boolean = false,
//    val showCountrySheet: Boolean = false,
//    val countrySearchQuery: String = "",
//    val countries: List<CountryData> = emptyList(),
//    val countriesSearch: List<CountryData> = emptyList(),
//    val error: String? = null,
//    val checkPhoneData : CheckPhoneData?=null,
    val isLoading: Boolean = false,
    var allLogs: List<CallLogItem> =  arrayListOf(),
    var searchQuery: String = "",
    var selectedSegment: Seg = Seg.ALL,
    var recentCalls : List<RecentCall> =  arrayListOf(),
    var favoriteCalls : List<Contact> =  arrayListOf(),
    var blocContacts : List<RecentCall> =  arrayListOf(),
)