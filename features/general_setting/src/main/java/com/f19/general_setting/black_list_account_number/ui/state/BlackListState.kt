package com.f19.general_setting.black_list_account_number.ui.state

import com.f19.model.response.AccountBlocked
import com.f19.model.response.AccountBlockedDomain

data class BlackListState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val page: Int = 0,
    val hasMore: Boolean = true,
    val blockedAccounts: List<AccountBlockedDomain> = emptyList(),
    val error: String? = null,
)