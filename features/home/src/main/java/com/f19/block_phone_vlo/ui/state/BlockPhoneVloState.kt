package com.f19.block_phone_vlo.ui.state

import com.f19.call.model.contacts.Contact
import com.f19.model.response.BlockedContactToDB
import com.f19.model.response.CountryData

data class BlockPhoneVloState(
    val phoneNumber: String = "",
    val contactName: String = "",
    val selectedCountryData: CountryData = CountryData(
        imageUrl = "https://flagcdn.com/vn.svg",
        name = "Việt Nam",
        code = "+84",
        regionCode = "VN"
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

