package com.f19.general_setting.add_black_list_account_number.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.AddItemListBankUseCase
import com.f19.domain.usecase.user.GetListBankUseCase
import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent
import com.f19.general_setting.add_black_list_account_number.ui.state.AddBlackListState
import com.f19.general_setting.black_list_account_number.ui.event.EventBlacklist
import com.f19.model.response.AccountBlocked
import com.f19.model.response.AddItemListBankParam
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddBlackListViewModel @Inject constructor(
    private val getListBankUseCase: GetListBankUseCase,
    private val addItemListBankUseCase: AddItemListBankUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AddBlackListState())
    val state: StateFlow<AddBlackListState> = _state.asStateFlow()

    init {
        fetchBanks()
    }

    private fun fetchBanks() {
        viewModelScope.launch {
            try {
                val result = getListBankUseCase.execute(0, 20)
                result.onSuccess { response ->
                    _state.update { currentState ->
                        currentState.copy(
                            banks = response.data?.content ?: emptyList(),
                            error = null
                        )
                    }
                    Log.d("AddBlackListViewModel", "Fetched banks: ${response.data?.content}")
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            error = e.message ?: ErrorMessages.UNKNOWN_ERROR
                        )
                    }
                    Log.e("AddBlackListViewModel", "Failed to fetch banks: ${e.message}")
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR
                    )
                }
                Log.e("AddBlackListViewModel", "Error fetching banks: $e")
            }
        }
    }

    fun onEvent(event: AddBlackListEvent) {
        when (event) {
            is AddBlackListEvent.UpdateAccountName -> {
                _state.update { it.copy(accountName = event.name) }
            }
            is AddBlackListEvent.UpdateAccountNumber -> {
                _state.update { it.copy(accountNumber = event.number) }
            }
            is AddBlackListEvent.UpdateBankCode -> {
                _state.update { it.copy(bankCode = event.code) }
            }
            is AddBlackListEvent.UpdateDate -> {
                _state.update { it.copy(date = event.date) }
            }
            is AddBlackListEvent.UpdateTime -> {
                _state.update { it.copy(time = event.time) }
            }
            is AddBlackListEvent.SelectBank -> {
                _state.update { it.copy(selectedBankCode = event.bankCode) }
            }
            is AddBlackListEvent.Submit -> {
                submitForm()
            }
        }
    }

    private fun submitForm() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val selectedBank = _state.value.banks.find { it.code == _state.value.selectedBankCode }
                val newAccount = AddItemListBankParam(
                    bankCode = selectedBank?.code ?: "",
                    accountNumber = _state.value.accountNumber ?: "",
                    accountName = _state.value.accountName ?: ""
                )
                // Gọi API để thêm tài khoản bằng addItemListBankUseCase
                val result = addItemListBankUseCase.execute(newAccount)
                result.onSuccess { response ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isSubmitted = true,
                            successMessage = "Thêm tài khoản đen thành công",
                            error = null
                        )
                    }
                    EventBlacklist.sendEvent(EventBlacklist.BlacklistEvent.RefreshBlackList)
                    Log.d("AddBlackListViewModel", "API response: $response")
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                            successMessage = null
                        )
                    }
                    Log.e("AddBlackListViewModel", "API error: ${e.message}")
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        successMessage = null
                    )
                }
                Log.e("AddBlackListViewModel", "Error submitting form: $e")
            }
        }
    }
}