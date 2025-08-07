package com.f19.report_phone.ui.event

sealed class ReportPhoneEvent {
    data class SetPhoneNumber(val phoneNumber: String) : ReportPhoneEvent()
    data class SetSelectedEmotion(val emotion: Int) : ReportPhoneEvent()
    data class SetSelectedDisturbanceType(val type: Int) : ReportPhoneEvent()
    data class SetSuggestedName(val name: String) : ReportPhoneEvent()
    data class SetComment(val comment: String) : ReportPhoneEvent()
    object SubmitReport : ReportPhoneEvent()
    object ResetState : ReportPhoneEvent()
} 