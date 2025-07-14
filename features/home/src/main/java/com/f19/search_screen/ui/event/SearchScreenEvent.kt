package com.f19.search_screen.ui.event

sealed class SearchScreenEvent {
    object NavigateBack: SearchScreenEvent()
    object NavigateToSearch: SearchScreenEvent()
}