package com.f19.general_setting.contact_request_detail.ui.event

sealed class ContactRequestDetailEvent {
    object Refresh : ContactRequestDetailEvent()
    object LoadMore : ContactRequestDetailEvent()
    object LoadHistory : ContactRequestDetailEvent()
    object LoadMoreHistory : ContactRequestDetailEvent()
    data class AcceptContactRequest(val requestId: String) : ContactRequestDetailEvent()
    data class RejectContactRequest(val requestId: String) : ContactRequestDetailEvent()
}