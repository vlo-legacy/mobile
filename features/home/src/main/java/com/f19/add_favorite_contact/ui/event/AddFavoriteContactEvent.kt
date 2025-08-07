package com.f19.add_favorite_contact.ui.event

sealed class AddFavoriteContactEvent {
    data class PhoneNumberChanged(val phoneNumber: String) : AddFavoriteContactEvent()
    data class ContactNameChanged(val name: String) : AddFavoriteContactEvent()
    object SubmitForm : AddFavoriteContactEvent()
    object ClearError : AddFavoriteContactEvent()
    object ResetForm : AddFavoriteContactEvent()
} 