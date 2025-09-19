package com.f19.report_bank_account.list_report

import androidx.lifecycle.ViewModel
import com.f19.remote.bankReport.BankReportRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel(assistedFactory = ListReportOfBankAccountViewModel.ListReportOfBankAccountViewModelFactory::class)
class ListReportOfBankAccountViewModel @AssistedInject constructor(
    @Assisted(ACCOUNT_NUMBER_ASSISTED) private val accountNumber: String,
    @Assisted(BANK_ID_ASSISTED) private val bankId: String,
    repository: BankReportRepository,
) : ViewModel() {
    val reportPaginated = repository.listReportByBankIdPaginated(
        accountNumber = accountNumber,
        bankId = bankId
    )

    @AssistedFactory
    interface ListReportOfBankAccountViewModelFactory {
        fun create(
            @Assisted(ACCOUNT_NUMBER_ASSISTED) accountNumber: String,
            @Assisted(BANK_ID_ASSISTED) bankId: String
        ): ListReportOfBankAccountViewModel
    }

    private companion object{
        const val ACCOUNT_NUMBER_ASSISTED = "accountNumber"
        const val BANK_ID_ASSISTED = "bankId"
    }
}