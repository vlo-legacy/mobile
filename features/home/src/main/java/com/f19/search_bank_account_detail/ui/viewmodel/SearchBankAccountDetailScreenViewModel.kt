package com.f19.search_bank_account_detail.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.model.Events
import com.f19.domain.usecase.search.impl.CreateSearchHistoryUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.SearchHistoryRequestHelper
import com.f19.model.response.SearchBankAccountDomainEntity
import com.f19.search_bank_account_detail.ui.state.SearchBankAccountDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@HiltViewModel
class SearchBankAccountDetailScreenViewModel @Inject constructor(
    private val createSearchHistoryUseCase: CreateSearchHistoryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchBankAccountDetailState())
    val state = _uiState.asStateFlow()

    fun init(bankAccountInfo: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity?) {
        bankAccountInfo?.let { info ->
            _uiState.update { it.copy(bankAccountInfo = info) }
            saveBankAccountToHistory(info)
        }
    }

    private fun saveBankAccountToHistory(bankAccountInfo: SearchBankAccountDomainEntity.BankAccountInfoDomainEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingHistory = true, errorMessage = null, successMessage = null) }

            try {
                val request = SearchHistoryRequestHelper.createBankAccountHistory(
                    bankAccountInfo = bankAccountInfo
                )

                createSearchHistoryUseCase
                    .execute(request)
                    .onSuccess { response ->
                        _uiState.update {
                            it.copy(
                                isSavingHistory = false,
                                successMessage = "Đã lưu vào lịch sử tìm kiếm"
                            )
                        }
                        EventBus.getDefault().post(Events.RefreshSearchBankHistory)
                    }
                    .onError { exception ->
                        _uiState.update {
                            it.copy(
                                isSavingHistory = false,
                                errorMessage = exception.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSavingHistory = false,
                        errorMessage = e.message ?: "Có lỗi xảy ra khi lưu lịch sử"
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}