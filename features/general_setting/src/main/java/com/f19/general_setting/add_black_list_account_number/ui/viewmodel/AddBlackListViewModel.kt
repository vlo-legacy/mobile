package com.f19.general_setting.add_black_list_account_number.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.AddItemListBankUseCase
import com.f19.domain.usecase.user.GetListBankUseCase
import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent
import com.f19.general_setting.add_black_list_account_number.ui.state.AddBlackListState
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.response.AccountBlocked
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
                            error = null,
                            successMessage = "Lấy danh sách ngân hàng thành công"
                        )
                    }
                    Log.d("AddBlackListViewModel", "Fetched banks: ${response.data?.content}")
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                            successMessage = null
                        )
                    }
                    Log.e("AddBlackListViewModel", "Failed to fetch banks: ${e.message}")
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        successMessage = null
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
                val newAccount = AccountBlocked(
                    id = "", // Generate or fetch ID from API
                    bankName = selectedBank?.name ?: "",
                    bankCode = _state.value.selectedBankCode ?: "",
                    countryName = "", // Fetch if needed
                    countryCode = "", // Fetch if needed
                    accountName = _state.value.accountName,
                    accountNumber = _state.value.accountNumber,
                    bankImageUrl = selectedBank?.imageUrl ?: ""
                )
                // Gọi API để thêm tài khoản
                // userSettingLocalRepository.addBlockedAccount(newAccount)
                _state.update { it.copy(isLoading = false, isSubmitted = true) }
                Log.d("AddBlackListViewModel", "Form submitted: $newAccount")
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: ErrorMessages.UNKNOWN_ERROR)
                }
                Log.e("AddBlackListViewModel", "Error submitting form: $e")
            }
        }
    }
}