package com.f19.report_bank_account.report

import com.f19.model.response.BankInfoDomainEntity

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
        get() =
            accountNumber.isNotBlank()
                    && accountName.isNotBlank()
                    && reportReason.isNotBlank()
                    && selectedBank.id.isNotBlank()
                    && accountName.length <= MAX_ACCOUNT_NAME_LENGTH
                    && accountNumber.length in MIN_ACCOUNT_NUMBER_LENGTH..MAX_ACCOUNT_NUMBER_LENGTH
                    && reportReason.length <= MAX_REPORT_REASON_LENGTH

    val isDataPrefilled: Boolean
        get() = prefilledAccountName.isNotBlank() && prefilledAccountNumber.isNotBlank() && prefilledBankId.isNotBlank()

    companion object {
        const val MAX_ACCOUNT_NAME_LENGTH = 50
        const val MAX_ACCOUNT_NUMBER_LENGTH = 16
        const val MIN_ACCOUNT_NUMBER_LENGTH = 8
        const val MAX_REPORT_REASON_LENGTH = 500
    }
}
