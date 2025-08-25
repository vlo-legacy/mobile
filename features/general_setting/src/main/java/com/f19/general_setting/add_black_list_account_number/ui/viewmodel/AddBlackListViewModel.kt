package com.f19.general_setting.add_black_list_account_number.ui.viewmodel

import android.util.Log
import android.widget.Toast
import androidx.compose.ui.res.stringResource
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
import android.content.Context
import com.f19.common.constants.Destination
import dagger.hilt.android.qualifiers.ApplicationContext

@HiltViewModel
class AddBlackListViewModel @Inject constructor(
    private val getListBankUseCase: GetListBankUseCase,
    private val addItemListBankUseCase: AddItemListBankUseCase,
    @ApplicationContext private val context: Context  // Thêm dòng này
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
                        )
                    }
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            error = e.message ?: ErrorMessages.UNKNOWN_ERROR
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: ErrorMessages.UNKNOWN_ERROR
                    )
                }
            }
        }
    }

    fun onEvent(event: AddBlackListEvent,navController: androidx.navigation.NavController? = null) {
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
                submitForm(navController)
            }
        }
    }

    private fun submitForm(navController: androidx.navigation.NavController? = null) {
        _state.update { it.copy(isLoading = true,) }
        viewModelScope.launch {
            try {
                val selectedBank = _state.value.banks.find { it.code == _state.value.selectedBankCode }
                val newAccount = AddItemListBankParam(
                    bankCode = selectedBank?.code ?: "",
                    accountNumber = _state.value.accountNumber,
                    accountName = _state.value.accountName
                )
                // Gọi API để thêm tài khoản bằng addItemListBankUseCase
                val result = addItemListBankUseCase.execute(newAccount)
                result.onSuccess { response ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isSubmitted = true,
                        )
                    }
                    Toast.makeText(context, context.getString(com.f19.l10n.R.string.abl_message_add_success), Toast.LENGTH_SHORT).show()
                    EventBlacklist.sendEvent(EventBlacklist.BlacklistEvent.RefreshBlackList)
                    navController?.navigateUp()
                }.onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                        )
                    }
                    Toast.makeText(context, e.message ?: ErrorMessages.UNKNOWN_ERROR, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                    )
                }
                Toast.makeText(context, e.message ?: ErrorMessages.UNKNOWN_ERROR, Toast.LENGTH_SHORT).show()
            }
        }
    }
}