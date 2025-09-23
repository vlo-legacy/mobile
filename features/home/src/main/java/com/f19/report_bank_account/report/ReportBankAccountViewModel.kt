package com.f19.report_bank_account.report

import androidx.compose.ui.util.fastFilter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.impl.GetListBankUseCase
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.common.onSuccess
import com.f19.model.response.BankInfoDomainEntity
import com.f19.model.response.BankListDataDomainEntity
import com.f19.remote.bankReport.BankReportRepository
import com.f19.report_bank_account.list_blacklist_bank_account.BlacklistBankEvent
import com.f19.report_bank_account.list_blacklist_bank_account.BlacklistBankEventBus
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ReportBankAccountViewModel.ReportBankAccountViewModelFactory::class)
class ReportBankAccountViewModel @AssistedInject constructor(
    @Assisted(ACCOUNT_NUMBER_ASSISTED) accountNumber: String,
    @Assisted(ACCOUNT_NAME) accountName: String,
    @Assisted(BANK_ID_ASSISTED) private val bankId: String,
    private val repository: BankReportRepository,
    private val getListBankUseCase: GetListBankUseCase,
) : ViewModel() {
    private val _bankQueryString = MutableStateFlow("")
    val bankQueryString = _bankQueryString.asStateFlow()

    private val _listBankState = MutableStateFlow<Resource<BankListDataDomainEntity>>(Resource.idle())
    val listBankState = _listBankState.combine(bankQueryString) { listBankResource, query ->
        listBankResource.map {
            if (query.isNotBlank()) {
                it.copy(
                    content = it.content.fastFilter { bankInfoDomainEntity ->
                        bankInfoDomainEntity.name.contains(query, ignoreCase = true)
                                || bankInfoDomainEntity.code.contains(query, ignoreCase = true)
                    }
                )
            } else it
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        Resource.idle()
    )

    private val _reportBankState = MutableStateFlow<Resource<Unit>>(Resource.idle())
    val reportBankState = _reportBankState.asStateFlow()

    private val _uiModel = MutableStateFlow(
        ReportBankAccountUiModel(
            prefilledAccountName = accountName,
            prefilledAccountNumber = accountNumber,
            prefilledBankId = bankId
        )
    )
    val uiModel = _uiModel.asStateFlow()

    init {
        getAllAvailableBanks()
    }

    fun onSelectBank(bank: BankInfoDomainEntity) {
        _uiModel.update {
            it.copy(selectedBank = bank)
        }
    }

    fun onBankQueryChange(query: String) {
        _bankQueryString.value = query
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
            ).onSuccess {
                BlacklistBankEventBus.postEvent(BlacklistBankEvent.RefreshBlacklistBank)
            }
        }
    }

    private fun getAllAvailableBanks() {
        _listBankState.value = Resource.loading()
        viewModelScope.launch(Dispatchers.IO) {
            _listBankState.value = getListBankUseCase
                .getAllAvailableBank()
                .onSuccess {
                    it
                        .content
                        .find { bankInfoDomainEntity ->
                            bankInfoDomainEntity.id == bankId
                        }?.let { selectedBank -> onSelectBank(selectedBank) }
                }
        }
    }

    @AssistedFactory
    interface ReportBankAccountViewModelFactory {
        fun create(
            @Assisted(ACCOUNT_NUMBER_ASSISTED) accountNumber: String,
            @Assisted(ACCOUNT_NAME) accountName: String,
            @Assisted(BANK_ID_ASSISTED) bankId: String,
        ): ReportBankAccountViewModel
    }

    private companion object {
        const val ACCOUNT_NUMBER_ASSISTED = "accountNumber"
        const val ACCOUNT_NAME = "accountName"
        const val BANK_ID_ASSISTED = "bankId"
    }
}