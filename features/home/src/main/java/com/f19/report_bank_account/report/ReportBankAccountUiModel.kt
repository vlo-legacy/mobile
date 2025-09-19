package com.f19.report_bank_account.report

import com.f19.model.response.BankInfoDomainEntity
import com.f19.model.response.BankListDataDomainEntity

data class ReportBankAccountUiModel(
    val selectedBank: BankInfoDomainEntity = BankInfoDomainEntity(),
    val accountNumber: String = "",
    val accountName: String = "",
    val reportReason: String = "",
    val listBank: List<BankInfoDomainEntity> = emptyList(),
) {
    val isEnabledReportButton: Boolean
        get() = accountNumber.isNotBlank() && accountName.isNotBlank() && reportReason.isNotBlank() && selectedBank.id.isNotBlank()
}
