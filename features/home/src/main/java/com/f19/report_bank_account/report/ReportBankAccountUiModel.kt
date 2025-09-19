package com.f19.report_bank_account.report

import com.f19.model.response.BankInfoDomainEntity
import com.f19.model.response.BankListDataDomainEntity

data class ReportBankAccountUiModel(
    val selectedBank: BankInfoDomainEntity = BankInfoDomainEntity(),
    private val prefilledAccountName: String,
    private val prefilledAccountNumber: String,
    private val prefilledBankId: String,
    val accountNumber: String = prefilledAccountNumber,
    val accountName: String = prefilledAccountName,
    val reportReason: String = "",
) {
    val isEnabledReportButton: Boolean
        get() = accountNumber.isNotBlank() && accountName.isNotBlank() && reportReason.isNotBlank() && selectedBank.id.isNotBlank()

    val isDataPrefilled: Boolean
        get() = prefilledAccountName.isNotBlank() && prefilledAccountNumber.isNotBlank() && prefilledBankId.isNotBlank()
}
