package com.f19.call.model

sealed class Events {
    data object RefreshCallLog : Events()
    data object RefreshBlockedContacts : Events()
    data object RefreshContacts : Events()
    data object RefreshFavouriteContacts : Events()
}