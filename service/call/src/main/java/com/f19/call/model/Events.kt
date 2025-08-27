package com.f19.call.model

sealed class Events {
    data object RefreshCallLog : Events()
    data object InitCallLogIfPermissionGranted : Events()
    data object RefreshBlockedContacts : Events()
    data object RefreshContacts : Events()
    data object RefreshFavouriteContacts : Events()
    data object RefreshSearchProfileHistory : Events()
    data object RefreshSearchHotlineHistory : Events()
    data object RefreshSearchBankHistory : Events()
    data object RefreshSearchPersonalTaxHistory : Events()
    data object RefreshSearchBusinessTaxHistory : Events()
    data object RefreshSearchHistory : Events()
}