package com.f19.delete_contact.ui.state

import com.f19.call.model.ContactInfo
import com.f19.model.response.CountryData

data class EditContactScreenState(
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val countryCode: String = "+84",
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val firstNameError: String? = null,
    val phoneNumberError: String? = null,
    val showImagePickerBottomSheet: Boolean = false,
    val profileImageUri: String? = null,
    val showPermissionDeniedDialog: Boolean = false,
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
    val dataInContact:ContactInfo?=null
) 