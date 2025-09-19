package com.f19.report_bank_account.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.impl.GetListBankUseCase
import com.f19.model.common.Resource
import com.f19.model.response.BankInfoDomainEntity
import com.f19.model.response.BankListDataDomainEntity
import com.f19.remote.bankReport.BankReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportBankAccountViewModel @Inject constructor(
    private val repository: BankReportRepository,
    private val getListBankUseCase: GetListBankUseCase,
) : ViewModel() {
    private val _listBankState = MutableStateFlow<Resource<BankListDataDomainEntity>>(Resource.idle())
    val listBankState = _listBankState.asStateFlow()

    private val _reportBankState = MutableStateFlow<Resource<Unit>>(Resource.idle())
    val reportBankState = _reportBankState.asStateFlow()

    private val _uiModel = MutableStateFlow(ReportBankAccountUiModel())
    val uiModel = _uiModel.asStateFlow()

    init {
        getAllAvailableBanks()
    }

    fun onSelectBank(bank: BankInfoDomainEntity) {
        _uiModel.update {
            it.copy(selectedBank = bank)
        }
    }

    fun onAccountNumberChange(accountNumber: String) {
        _uiModel.update {
            it.copy(accountNumber = accountNumber)
        }
    }

    fun onAccountNameChange(accountName: String) {
        _uiModel.update {
            it.copy(accountName = accountName)
        }
    }

    fun onReportReasonChange(reportReason: String) {
        _uiModel.update {
            it.copy(reportReason = reportReason)
        }
    }

    fun reportBank() {
        val currentModel = _uiModel.value
        if (currentModel.isEnabledReportButton.not()) return

        _reportBankState.value = Resource.loading()
        viewModelScope.launch(Dispatchers.IO) {
            _reportBankState.value = repository.reportBankAccount(
                bankId = currentModel.selectedBank.id,
                accountNumber = currentModel.accountNumber,
                accountName = currentModel.accountName,
                description = currentModel.reportReason
            )
        }
    }

    private fun getAllAvailableBanks() {
        _listBankState.value = Resource.loading()
        viewModelScope.launch(Dispatchers.IO) {
            _listBankState.value = getListBankUseCase.getAllAvailableBank()
        }
    }
}