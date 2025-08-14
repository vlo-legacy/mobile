package com.f19.add_contact.ui.state

data class AddContactScreenState(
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
    val showPermissionDeniedDialog: Boolean = false
) 