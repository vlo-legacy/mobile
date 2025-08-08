package com.f19.add_contact.ui.state

data class AddContactScreenState(
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val countryCode: String = "+84",
    val isLoading: Boolean = false,
    val error: String? = null
) 