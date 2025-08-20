package com.f19.general_setting.contact_request_detail.ui.state

import com.f19.model.response.ContactRequestData

data class ContactRequestDetailState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val contactRequestResponse: ContactRequestData? = null
)