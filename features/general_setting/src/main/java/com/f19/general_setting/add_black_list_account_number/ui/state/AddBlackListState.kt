package com.f19.general_setting.add_black_list_account_number.ui.state

import com.f19.model.response.AccountBlocked

data class AddBlackListState(
    val accountName: String = "",
    val accountNumber: String = "",
    val bankCode: String = "",
    val date: String = "",
    val time: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false
)