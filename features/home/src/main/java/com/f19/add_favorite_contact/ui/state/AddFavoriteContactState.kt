package com.f19.add_favorite_contact.ui.state

data class AddFavoriteContactState(
    val isLoading: Boolean = false,
    val phoneNumber: String = "",
    val contactName: String = "",
    val error: String? = null,
    val success: Boolean = false,
    val isPhoneNumberValid: Boolean = false,
    val isFormValid: Boolean = false
) 