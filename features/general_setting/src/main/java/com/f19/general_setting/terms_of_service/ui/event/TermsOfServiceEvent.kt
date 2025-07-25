package com.f19.general_setting.terms_of_service.ui.event

sealed class TermsOfServiceEvent {
    object LoadTermsOfService : TermsOfServiceEvent()
    object ClearError : TermsOfServiceEvent()
} 