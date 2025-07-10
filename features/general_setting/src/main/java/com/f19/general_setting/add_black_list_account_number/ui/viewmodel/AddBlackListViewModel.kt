package com.f19.general_setting.black_list_account_number.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.GetBlackListUseCase
import com.f19.general_setting.add_black_list_account_number.ui.event.AddBlackListEvent
import com.f19.general_setting.add_black_list_account_number.ui.state.AddBlackListState
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.response.AccountBlocked
import com.f19.model.response.BlackListResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddBlackListViewModel @Inject constructor(
    private val getBlackListUseCase: GetBlackListUseCase,
    private val userSettingLocalRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddBlackListState())
    val state: StateFlow<AddBlackListState> = _state.asStateFlow()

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
            is AddBlackListEvent.Submit -> {
                submitForm()
            }
        }
    }

    private fun submitForm() {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                // TODO: Implement API call to submit form data
                val newAccount = AccountBlocked(
                    id = "", // Generate or fetch ID from API
                    bankName = "", // Fetch from bankCode if needed
                    bankCode = _state.value.bankCode,
                    countryName = "", // Fetch if needed
                    countryCode = "", // Fetch if needed
                    accountName = _state.value.accountName,
                    accountNumber = _state.value.accountNumber,
                    bankImageUrl = "" // Fetch if needed
                )
                // Gọi API để thêm tài khoản (ví dụ)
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