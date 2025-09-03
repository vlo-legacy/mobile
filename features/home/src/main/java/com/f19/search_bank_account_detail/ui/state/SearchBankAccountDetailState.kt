package com.f19.search_bank_account_detail.ui.state

import com.f19.model.response.BankAccountInfo
import com.f19.model.response.SearchBankAccountDomainEntity

data class SearchBankAccountDetailState(
    val isLoading: Boolean = false,
    val bankAccountInfo: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSavingHistory: Boolean = false
)