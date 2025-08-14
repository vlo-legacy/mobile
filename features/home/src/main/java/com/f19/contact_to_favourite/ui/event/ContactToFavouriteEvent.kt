package com.f19.contact_to_favourite.ui.event

import com.f19.call.model.contacts.Contact

sealed class ContactToFavouriteEvent {
    data object OnBackClick : ContactToFavouriteEvent()
    data object OnSearchClick : ContactToFavouriteEvent()
    data object OnSearchClose : ContactToFavouriteEvent()
    data object OnSearchClear : ContactToFavouriteEvent()
    data class OnSearchTextChange(val text: String) : ContactToFavouriteEvent()
    data class OnContactClick(val contact: Contact) : ContactToFavouriteEvent()
    data object OnClearMessage : ContactToFavouriteEvent()
}
