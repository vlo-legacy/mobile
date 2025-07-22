package com.f19.block_phone_vlo.ui.state

import com.f19.call.model.contacts.Contact

data class BlockPhoneVloState(
    val phoneNumber: String = "",
    val selectedCountryData: CountryData = CountryData(
        imageUrl = "https://flagcdn.com/vn.svg",
        name = "Việt Nam",
        code = "+84"
    ),
)

data class CountryData(
    val imageUrl: String,
    val name: String,
    val code: String
)