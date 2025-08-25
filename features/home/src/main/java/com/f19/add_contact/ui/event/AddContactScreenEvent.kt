package com.f19.add_contact.ui.event

import com.f19.block_phone_vlo.ui.event.BlockPhoneVloEvent
import com.f19.block_phone_vlo.ui.state.CountryData

sealed class AddContactScreenEvent {
    data class UpdateFirstName(val firstName: String) : AddContactScreenEvent()
    data class UpdateLastName(val lastName: String) : AddContactScreenEvent()
    data class UpdatePhoneNumber(val phoneNumber: String) : AddContactScreenEvent()
    data class UpdateCountryCode(val countryCode: String) : AddContactScreenEvent()
    object SaveContact : AddContactScreenEvent()
    object ShowImagePickerBottomSheet : AddContactScreenEvent()
    object HideImagePickerBottomSheet : AddContactScreenEvent()
    object TakePhoto : AddContactScreenEvent()
    object ChooseFromGallery : AddContactScreenEvent()
    object DeleteCurrentPhoto : AddContactScreenEvent()
    data class UpdateProfileImage(val imageUri: String) : AddContactScreenEvent()
    object ShowPermissionDeniedDialog : AddContactScreenEvent()
    object HidePermissionDeniedDialog : AddContactScreenEvent()
    data class CountrySearchQueryChanged(val query: String): AddContactScreenEvent()
    data class CountrySelected(val country: CountryData): AddContactScreenEvent()
} 