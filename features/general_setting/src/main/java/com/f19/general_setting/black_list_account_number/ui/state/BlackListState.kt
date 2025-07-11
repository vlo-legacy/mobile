package com.f19.general_setting.black_list_account_number.ui.state

import com.f19.model.response.AccountBlocked

data class BlackListState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val page: Int = 0,
    val hasMore: Boolean = true,
    val blockedAccounts: List<AccountBlocked> = emptyList(),
    val error: String? = null,
    val successMessage: String? = null // Thêm trường successMessage
)