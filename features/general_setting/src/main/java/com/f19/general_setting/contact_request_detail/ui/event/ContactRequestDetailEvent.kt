package com.f19.general_setting.contact_request_detail.ui.event

sealed class ContactRequestDetailEvent {
    data class AcceptContactRequest(val requestId: String) : ContactRequestDetailEvent()
    data class RejectContactRequest(val requestId: String) : ContactRequestDetailEvent()
}