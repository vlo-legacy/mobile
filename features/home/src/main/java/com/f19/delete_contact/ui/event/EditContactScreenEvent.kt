package com.f19.delete_contact.ui.event

import com.f19.block_phone_vlo.ui.state.CountryData

sealed class EditContactScreenEvent {
    data class UpdateFirstName(val firstName: String) : EditContactScreenEvent()
    data class UpdateLastName(val lastName: String) : EditContactScreenEvent()
    data class UpdatePhoneNumber(val phoneNumber: String) : EditContactScreenEvent()
    data class UpdateCountryCode(val countryCode: String) : EditContactScreenEvent()
    object UpdateContact : EditContactScreenEvent()
    object ShowImagePickerBottomSheet : EditContactScreenEvent()
    object HideImagePickerBottomSheet : EditContactScreenEvent()
    object TakePhoto : EditContactScreenEvent()
    object ChooseFromGallery : EditContactScreenEvent()
    object DeleteCurrentPhoto : EditContactScreenEvent()
    data class UpdateProfileImage(val imageUri: String) : EditContactScreenEvent()
    object ShowPermissionDeniedDialog : EditContactScreenEvent()
    object HidePermissionDeniedDialog : EditContactScreenEvent()
    data class CountrySearchQueryChanged(val query: String): EditContactScreenEvent()
    data class CountrySelected(val country: CountryData): EditContactScreenEvent()
} 