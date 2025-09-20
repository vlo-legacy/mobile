package com.f19.call_ui_handle.viewmodel

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getSimInfo
import com.f19.call.helpers.CallUtils
import com.f19.call_ui_handle.state.CallUiHandleState
import com.f19.call_ui_handle.state.CallUiMode
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CallUiViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CallUiHandleState())
    val state = _uiState.asStateFlow()

    fun checkNumberOfSim() = context.getSimInfo().sortedBy { it.id }.size


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun loadSimAccounts() {
        viewModelScope.launch {
            try {
                val simAccounts = context.getSimInfo().sortedBy { it.id }
                _uiState.update { it.copy(simAccounts = simAccounts) }
            } catch (e: Exception) {

            }
        }
    }

    /**
     * Xử lý cuộc gọi với logic thông minh:
     * - Nếu chỉ có 1 SIM: gọi trực tiếp
     * - Nếu có nhiều SIM và đã có SIM mặc định: gọi với SIM mặc định
     * - Nếu có nhiều SIM nhưng chưa có SIM mặc định: hiển thị dialog chọn SIM
     */
    fun handleCall(phoneNumber: String, onDismiss: () -> Unit) {
        val simCount = checkNumberOfSim()
        
        when {
            // Trường hợp 1: Không có SIM hoặc chỉ có 1 SIM
            simCount <= 1 -> {
                callDirectly(phoneNumber, onDismiss)
            }
            // Trường hợp 2: Có nhiều SIM và đã có SIM mặc định
            simCount > 1 && hasDefaultSim() -> {
                callWithDefaultSim(phoneNumber, onDismiss)
            }
            // Trường hợp 3: Có nhiều SIM nhưng chưa có SIM mặc định
            else -> {
                showSimSelectionDialog(phoneNumber)
            }
        }
    }
    
    /**
     * Gọi điện trực tiếp không cần chọn SIM
     */
    private fun callDirectly(phoneNumber: String, onDismiss: () -> Unit) {
        CallUtils.handleCall(
            context = context,
            number = phoneNumber,
            onShowSimSelection = { _, _ -> /* Không cần xử lý */ },
            defaultSimIndex = null
        )
        onDismiss()
    }
    
    /**
     * Gọi điện với SIM mặc định
     */
    private fun callWithDefaultSim(phoneNumber: String, onDismiss: () -> Unit) {
        val defaultSimIndex = getCurrentDefaultSimIndex()
        CallUtils.onSimChosen(
            context = context,
            simIndex = defaultSimIndex,
            setDefault = false,
            pendingNumber = phoneNumber,
            onSaveDefault = { /* Không cần lưu vì đã có SIM mặc định */ },
            onDismiss = { onDismiss() }
        )
    }
    
    /**
     * Hiển thị dialog chọn SIM để gọi
     */
    private fun showSimSelectionDialog(phoneNumber: String) {
        loadSimAccounts()
        _uiState.update {
            it.copy(
                mode = CallUiMode.CALL_WITH_SIM,
                phoneNumber = phoneNumber
            )
        }
    }


    /**
     * Hiển thị dialog chỉ để cài đặt SIM mặc định (không gọi điện)
     */
    fun showSetDefaultSimDialog() {
        loadSimAccounts()
        _uiState.update {
            it.copy(mode = CallUiMode.SET_DEFAULT_SIM)
        }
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
            onDismiss = { resetState() }
        )
    }

    /**
     * Cài đặt SIM mặc định
     * @param simIndex Index của SIM (-1 để xóa SIM mặc định)
     */
    fun setDefaultSim(simIndex: Int) {
        context.baseConfig.useMainSIM = if (simIndex < 0) "" else simIndex.toString()
        resetState()
    }

    fun dismiss() {
        resetState()
    }

    private fun resetState() {
        _uiState.update {
            it.copy(
                mode = CallUiMode.NONE,
                phoneNumber = "",
                simAccounts = emptyList()
            )
        }
    }

    fun getCurrentDefaultSimIndex(): Int {
        val defaultSim = context.baseConfig.useMainSIM
        return defaultSim?.toIntOrNull() ?: -1
    }

    /**
     * Kiểm tra xem đã có SIM mặc định chưa
     */
    fun hasDefaultSim(): Boolean {
        return !context.baseConfig.useMainSIM.isNullOrEmpty()
    }
}
