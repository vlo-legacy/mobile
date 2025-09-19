package com.f19.report_bank_account.list_report

import androidx.lifecycle.ViewModel
import com.f19.remote.bankReport.BankReportRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel(assistedFactory = ListReportOfBankAccountViewModel.ListReportOfBankAccountViewModelFactory::class)
class ListReportOfBankAccountViewModel @Inject constructor(
    @Assisted private val accountNumber: String,
    @Assisted private val bankId: String,
    repository: BankReportRepository,
) : ViewModel() {
    val reportPaginated = repository.listReportByBankIdPaginated(
        accountNumber = accountNumber,
        bankId = bankId
    )

    @AssistedFactory
    interface ListReportOfBankAccountViewModelFactory {
        fun create(accountNumber: String, bankId: String): ListReportOfBankAccountViewModel
    }
}