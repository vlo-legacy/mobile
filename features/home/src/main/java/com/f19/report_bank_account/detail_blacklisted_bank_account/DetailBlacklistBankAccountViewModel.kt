package com.f19.report_bank_account.detail_blacklisted_bank_account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.model.common.Resource
import com.f19.model.response.CountBankAccountReportDomainEntity
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.remote.bankReport.BankReportRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel(assistedFactory = DetailBlacklistBankAccountViewModel.DetailBlacklistBankAccountViewModelFactory::class)
class DetailBlacklistBankAccountViewModel @AssistedInject constructor(
    @Assisted(DetailBlacklistBankAccountViewModelFactory.ACCOUNT_NUMBER_ASSISTED) private val accountNumber: String,
    @Assisted(DetailBlacklistBankAccountViewModelFactory.BANK_ID_ASSISTED) private val bankId: String,
    private val repository: BankReportRepository,
) : ViewModel() {
    private val _reportCountState = MutableStateFlow<Resource<CountBankAccountReportDomainEntity>>(Resource.idle())
    val reportCountState = _reportCountState.asStateFlow()

    private val _bankAccountDetailState = MutableStateFlow<Resource<ReportedBankAccountDomainEntity>>(Resource.idle())
    val bankAccountDetailState = _bankAccountDetailState.asStateFlow()

    init {
        getTotalReportCount()
        getBankAccountDetail()
    }

    private fun getTotalReportCount() {
        _reportCountState.value = Resource.loading()
        viewModelScope.launch(Dispatchers.IO) {
            _reportCountState.value = repository.getTotalReportedBankAccountCount(
                accountNumber = accountNumber,
                bankId = bankId
            )
        }
    }

    private fun getBankAccountDetail() {
        _bankAccountDetailState.value = Resource.loading()
        viewModelScope.launch(Dispatchers.IO) {
            _bankAccountDetailState.value = repository.getReportedBankAccountDetail(
                accountNumber = accountNumber,
                bankId = bankId
            )
        }
    }

    @AssistedFactory
    interface DetailBlacklistBankAccountViewModelFactory {
        fun create(
            @Assisted(ACCOUNT_NUMBER_ASSISTED) accountNumber: String,
            @Assisted(BANK_ID_ASSISTED) bankId: String
        ): DetailBlacklistBankAccountViewModel

        companion object{
            const val ACCOUNT_NUMBER_ASSISTED = "accountNumber"
            const val BANK_ID_ASSISTED = "bankId"
        }
    }
}