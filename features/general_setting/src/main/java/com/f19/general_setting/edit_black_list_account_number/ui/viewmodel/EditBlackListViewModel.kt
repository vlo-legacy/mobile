package com.f19.general_setting.edit_black_list_account_number.ui.viewmodel

import android.util.Log
import android.widget.Toast
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.impl.EditItemListBankUseCase
import com.f19.domain.usecase.user.impl.GetListBankUseCase
import com.f19.general_setting.black_list_account_number.ui.event.EventBlacklist
import com.f19.general_setting.edit_black_list_account_number.ui.event.EditBlackListEvent
import com.f19.general_setting.edit_black_list_account_number.ui.state.EditBlackListState
import com.f19.model.response.EditItemListBankParam
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.Context
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import dagger.hilt.android.qualifiers.ApplicationContext

@HiltViewModel
class EditBlackListViewModel @Inject constructor(
    private val getListBankUseCase: GetListBankUseCase,
    private val editItemListBankUseCase: EditItemListBankUseCase,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(EditBlackListState())
    val state: StateFlow<EditBlackListState> = _state.asStateFlow()

    private val initialBankCode: String = savedStateHandle.get<String>("bankCode") ?: ""
    private val initialId: String = savedStateHandle.get<String>("id") ?: ""
    private val initialAccountName: String = savedStateHandle.get<String>("accountName") ?: ""
    private val initialAccountNumber: String = savedStateHandle.get<String>("accountNumber") ?: ""

    init {
        _state.update {
            it.copy(
                id = initialId,
                selectedBankCode = initialBankCode.takeIf { it.isNotBlank() },
                accountName = initialAccountName,
                accountNumber = initialAccountNumber
            )
        }
        fetchBanks()
    }

    private fun fetchBanks() {
        viewModelScope.launch {
            try {
                val result = getListBankUseCase.execute(0, 20)
                result.onSuccess { response ->
                    val banks = response.data?.content ?: emptyList()
                    // Kiểm tra xem initialBankCode có trong danh sách banks không
                    val validBankCode = banks.find { it.code == initialBankCode }?.code
                    _state.update { currentState ->
                        currentState.copy(
                            banks = banks,
                            selectedBankCode = validBankCode ?: currentState.selectedBankCode,
                            error = if (validBankCode == null && initialBankCode.isNotBlank()) {
                                "Ngân hàng không hợp lệ: $initialBankCode"
                            } else if (initialBankCode.isBlank()) {
                                "Không có mã ngân hàng được cung cấp"
                            } else {
                                null
                            }
                        )
                    }
                    Log.d(
                        "EditBlackListViewModel",
                        "Fetched banks: ${banks.map { it.code }}, selectedBankCode: ${validBankCode ?: state.value.selectedBankCode}"
                    )
                }.onError { e ->
                    _state.update {
                        it.copy(
                            error = e.message ?: ErrorMessages.UNKNOWN_ERROR
                        )
                    }
                    Log.e("EditBlackListViewModel", "Failed to fetch banks: ${e.message}")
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

    fun onEvent(
        event: EditBlackListEvent,
        navController: androidx.navigation.NavController? = null
    ) {
        when (event) {
            is EditBlackListEvent.UpdateAccountName -> {
                _state.update { it.copy(accountName = event.name) }
            }

            is EditBlackListEvent.UpdateAccountNumber -> {
                _state.update { it.copy(accountNumber = event.number) }
            }

            is EditBlackListEvent.SelectBank -> {
                _state.update { it.copy(selectedBankCode = event.bankCode) }
                Log.d("EditBlackListViewModel", "Selected bank: ${event.bankCode}")
            }

            is EditBlackListEvent.UpdateDate -> {
                _state.update { it.copy(date = event.date) }
            }

            is EditBlackListEvent.UpdateTime -> {
                _state.update { it.copy(time = event.time) }
            }

            is EditBlackListEvent.Submit -> {
                submitForm(event.id, navController)
            }
        }
    }

    private fun submitForm(id: String, navController: androidx.navigation.NavController? = null) {
        if (_state.value.selectedBankCode.isNullOrBlank() ||
            _state.value.accountNumber.isNullOrBlank() ||
            _state.value.accountName.isNullOrBlank() ||
            id.isBlank()
        ) {
            _state.update { it.copy(error = "Vui lòng nhập đầy đủ thông tin") }
            return
        }
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val selectedBank =
                    _state.value.banks.find { it.code == _state.value.selectedBankCode }
                val updatedAccount = EditItemListBankParam(
                    id = id,
                    bankCode = selectedBank?.code ?: "",
                    accountNumber = _state.value.accountNumber!!,
                    accountName = _state.value.accountName!!
                )
                // Gọi API để cập nhật tài khoản
                val result = editItemListBankUseCase.execute(updatedAccount)
                result.onSuccess { response ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isSubmitted = true,
                        )
                    }
                    EventBlacklist.sendEvent(EventBlacklist.BlacklistEvent.RefreshBlackList)
                    navController?.navigateUp()
                    Toast.makeText(
                        context,
                        context.getString(com.f19.l10n.R.string.dbl_edit_account_bl_success),
                        Toast.LENGTH_SHORT
                    ).show()
                }.onError { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                        )
                    }
                    Toast.makeText(
                        context,
                        e.message ?: ErrorMessages.UNKNOWN_ERROR,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                    )
                }
                Toast.makeText(
                    context,
                    e.message ?: ErrorMessages.UNKNOWN_ERROR,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
