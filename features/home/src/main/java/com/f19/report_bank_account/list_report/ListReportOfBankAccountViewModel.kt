package com.f19.report_bank_account.list_report

import androidx.lifecycle.ViewModel
import com.f19.remote.bankReport.BankReportRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel(assistedFactory = ListReportOfBankAccountViewModel.ListReportOfBankAccountViewModelFactory::class)
class ListReportOfBankAccountViewModel @AssistedInject constructor(
    @Assisted("accountNumber") private val accountNumber: String,
    @Assisted("bankId") private val bankId: String,
    repository: BankReportRepository,
) : ViewModel() {
    val reportPaginated = repository.listReportByBankIdPaginated(
        accountNumber = accountNumber,
        bankId = bankId
    )

    @AssistedFactory
    interface ListReportOfBankAccountViewModelFactory {
        fun create(
            @Assisted("accountNumber") accountNumber: String,
            @Assisted("bankId") bankId: String
        ): ListReportOfBankAccountViewModel
    }
}