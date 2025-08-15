package com.f19.search_phone_detail.ui.state

import com.f19.model.response.PhoneNumberInfo

data class SearchPhoneDetailState(
    val isLoading: Boolean = false,
    val phoneInfo: PhoneNumberInfo? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSavingHistory: Boolean = false
)