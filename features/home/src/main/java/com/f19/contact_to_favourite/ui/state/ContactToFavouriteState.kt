package com.f19.contact_to_favourite.ui.state

import com.f19.call.model.contacts.Contact

data class ContactToFavouriteState(
    val isLoading: Boolean = false,
    val allContacts: ArrayList<Contact> = arrayListOf(),
    val matchingContacts: List<Contact> = arrayListOf(),
    val isSearching: Boolean = false,
    val searchText: String = "",
    val success: String? = null,
    val error: String? = null,
)
