package com.f19.report_bank_account.list_blacklist_bank_account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.f19.remote.bankReport.BankReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class ListBlacklistBankAccountViewModel @Inject constructor(
    repository: BankReportRepository,
) : ViewModel() {
    private val _uiModel = MutableStateFlow(ListBlacklistBankAccountUiModel())
    val uiModel = _uiModel.asStateFlow()

    val reportedBankAccountPaginated =
        uiModel
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest {
                repository
                    .listReportedBankAccountPaginated(
                        status = it.selectedStatus.status,
                        accountNumber = it.queryString,
                    )
            }
            .cachedIn(viewModelScope)

    fun onSearchQueryChange(query: String) {
        _uiModel.update {
            it.copy(queryString = query)
        }
    }

    fun onStatusFilterChange(status: ListBlacklistBankAccountUiModel.StatusFilterCriteria) {
        _uiModel.update {
            it.copy(selectedStatus = status)
        }
    }
}