package com.f19.general_setting.edit_black_list_account_number.ui.state

import com.f19.model.response.BankInfo
import com.f19.model.response.BankInfoDomainEntity

data class EditBlackListState(
    val id: String? = null,
    val banks: List<BankInfoDomainEntity> = emptyList(),
    val selectedBankCode: String? = null,
    val accountName: String? = null,
    val accountNumber: String? = null,
    val date: String? = null,
    val time: String? = null,
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false,
    val error: String? = null
)