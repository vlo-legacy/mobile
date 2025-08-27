package com.f19.call_ui_handle.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.areMultipleSIMsAvailable
import com.f19.call.extensions.getSimInfo
import com.f19.call.helpers.CallUtils
import com.f19.call_ui_handle.state.CallUiHandleState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class CallUiViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallUiHandleState())
    val state = _uiState.asStateFlow()

    fun setPhoneNumber(phone: String) {
        _uiState.update { it.copy(phoneNumber = phone,isDefaultSimOnly=!it.isDefaultSimOnly) }
        callHandle(number = phone)
    }

    fun callHandle(number: String) {
        CallUtils.handleCall(
            context = context,
            number = number,
            onShowSimSelection = { simAccounts, phoneNumber ->
                _uiState.update { it.copy(simAccounts = simAccounts) }
                _uiState.update {
                    it.copy(
                        showSelectSim = true,
                    )
                }
            },
            defaultSimIndex = context.baseConfig.useMainSIM
        )
    }

    fun onDialogDismiss() {
        _uiState.update { it.copy(showSelectSim = false) }
    }

    fun onSimChosen(simIndex: Int, setDefault: Boolean, pendingNumber: String) {
        CallUtils.onSimChosen(
            context = context,
            simIndex = simIndex,
            setDefault = setDefault,
            pendingNumber = pendingNumber,
            onSaveDefault = { simIndexString ->
                context.baseConfig.useMainSIM = simIndexString
            },
            onDismiss = { onDialogDismiss() }
        )
    }

    fun setDefaultSim(simIndex: Int) {
        // Cài đặt sim mặc định mà không cần gọi điện
        context.baseConfig.useMainSIM = simIndex.toString()
        onDialogDismiss()
    }

    fun getCurrentDefaultSimIndex(): Int {
        val defaultSim = context.baseConfig.useMainSIM
        return defaultSim?.toIntOrNull() ?: 0
    }

    fun showDefaultSimSelection() {
        // Kiểm tra xem có nhiều SIM không
        if (context.areMultipleSIMsAvailable()) {
            // Luôn hiển thị dialog để user có thể chọn sim mặc định
            val simAccounts = context.getSimInfo().sortedBy { it.id }
            _uiState.update { it.copy(simAccounts = simAccounts) }
            _uiState.update {
                it.copy(
                    showSelectSim = true,
                    isDefaultSimOnly = true
                )
            }
        } else {
            // Chỉ có 1 SIM, tự động đặt làm mặc định
            context.baseConfig.useMainSIM = "0" // SIM1
        }
    }
}
