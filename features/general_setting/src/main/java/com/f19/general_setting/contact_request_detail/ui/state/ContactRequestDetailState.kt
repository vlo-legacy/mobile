package com.f19.general_setting.contact_request_detail.ui.state

import com.f19.model.response.GetContactHistoryRequestDomainEntity
import com.f19.model.response.GetContactRequestDomainEntity

data class ContactRequestDetailState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val contactRequestResponse: GetContactRequestDomainEntity? = null,
    val page: Int = 0,
    val hasMore: Boolean = true,
    // Contact History fields
    val isLoadingHistory: Boolean = false,
    val isLoadingMoreHistory: Boolean = false,
    val contactHistoryResponse: GetContactHistoryRequestDomainEntity? = null,
    val historyPage: Int = 0,
    val hasMoreHistory: Boolean = true
)