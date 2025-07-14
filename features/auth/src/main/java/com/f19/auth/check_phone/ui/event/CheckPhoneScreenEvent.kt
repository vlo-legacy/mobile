package com.f19.auth.check_phone.ui.event

import com.f19.auth.check_phone.ui.view.CountryData

sealed class CheckPhoneScreenEvent {
    data class PhoneNumberChanged(val number: String): CheckPhoneScreenEvent()
    object ContinueClicked: CheckPhoneScreenEvent()
    object ToggleCountrySheet: CheckPhoneScreenEvent()
    data class CountrySelected(val selectedCountry: CountryData): CheckPhoneScreenEvent()
    data class CountrySearchChanged(val query: String): CheckPhoneScreenEvent()
    object DismissCountrySheet: CheckPhoneScreenEvent()
    object GetAllCountry: CheckPhoneScreenEvent()
    object CreateFlowRegistration: CheckPhoneScreenEvent()
    object UpdateRegistration: CheckPhoneScreenEvent()
    object CreateFlowLogin: CheckPhoneScreenEvent()
    object SubmitLogin : CheckPhoneScreenEvent()
}