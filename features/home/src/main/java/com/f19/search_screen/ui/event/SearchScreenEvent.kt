package com.f19.search_screen.ui.event

import com.f19.search_screen.ui.state.Seg

sealed class SearchScreenEvent {
    object NavigateBack: SearchScreenEvent()
    object NavigateToSearch: SearchScreenEvent()
    data class OnSegmentSelected(val seg: Seg) : SearchScreenEvent()
    data class OnSearchQueryChange(val query: String) : SearchScreenEvent()
    object OnSearchAll : SearchScreenEvent()
    object OnSearchPhone : SearchScreenEvent()
    object OnSearchSTK : SearchScreenEvent()
    object OnSearchPersonalTaxIdentificationNumber : SearchScreenEvent()
    object OnSearchBusinessTaxIdentificationNumber : SearchScreenEvent()
    object OnSearchSMS : SearchScreenEvent()
    object OnSearchHotline : SearchScreenEvent()
    object OnSearchAllVLo : SearchScreenEvent()
    data class OnCall(val phoneNumber: String) : SearchScreenEvent()
    object OnCallUiHandleDismiss : SearchScreenEvent()
}