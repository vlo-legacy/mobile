package com.f19.auth.check_phone.ui
import com.f19.resource.R
data class CheckPhoneScreenState(
    val phoneNumber: String = "",
//    val countryCode: String = "+84",
//    val countryFlagRes: Int = R.drawable.vn,
    val selectedCountryData: CountryData=CountryData(R.drawable.vn, "Việt Nam", "+84"),
    val isContinueEnabled: Boolean = false,
    val showCountrySheet: Boolean = false,
    val countrySearchQuery: String = "",
    val countries: List<CountryData> = emptyList(),
    val countriesSearch: List<CountryData> = emptyList()
)
