package com.f19.block_phone_vlo.ui.state

import com.f19.call.model.contacts.Contact
import com.f19.model.response.BlockedContactToDB

data class BlockPhoneVloState(
    val phoneNumber: String = "",
    val contactName: String = "",
    val selectedCountryData: CountryData = CountryData(
        imageUrl = "https://flagcdn.com/vn.svg",
        name = "Việt Nam",
        code = "+84"
    ),
    val countrySearchQuery: String = "",
    val filteredCountries: List<CountryData> = emptyList(),
    val suggestedCountries: List<CountryData> = emptyList(),
    val allCountries: List<CountryData> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val blockContactsVlo: List<BlockedContactToDB> = emptyList(),
)

data class CountryData(
    val imageUrl: String,
    val name: String,
    val code: String
)