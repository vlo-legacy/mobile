package com.f19.general_setting.detail_black_list_account_number.ui.state

data class DetailBlackListState(
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val error: String? = null,
    val isDeleted: Boolean = false
)
