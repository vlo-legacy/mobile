package com.f19.add_contact.ui.event

sealed class AddContactScreenEvent {
    data class UpdateFirstName(val firstName: String) : AddContactScreenEvent()
    data class UpdateLastName(val lastName: String) : AddContactScreenEvent()
    data class UpdatePhoneNumber(val phoneNumber: String) : AddContactScreenEvent()
    data class UpdateCountryCode(val countryCode: String) : AddContactScreenEvent()
    object SaveContact : AddContactScreenEvent()
} 