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

    // Mode 1: Gọi điện với chọn SIM
    fun initiateCall(phoneNumber: String, onDismiss: () -> Unit) {
        _uiState.update {
            it.copy(
                mode = CallUiMode.CALL_WITH_SIM,
                phoneNumber = phoneNumber
            )
        }

        // Xử lý logic gọi điện
        handleSingleSimCallLogic(phoneNumber, onDismiss)
    }

    fun mainSimCall(phoneNumber: String, onDismiss: () -> Unit) {
        _uiState.update {
            it.copy(
                mode = CallUiMode.CALL_WITH_SIM,
                phoneNumber = phoneNumber
            )
        }

        // Xử lý logic gọi điện cho máy chỉ có 1 SIM
        handleSingleSimCallLogic(phoneNumber, onDismiss)
    }

    fun callWithDefaultSim(phoneNumber: String, onDismiss: () -> Unit) {
        _uiState.update {
            it.copy(
                mode = CallUiMode.CALL_WITH_SIM,
                phoneNumber = phoneNumber
            )
        }

        // Xử lý logic gọi điện với SIM mặc định
        handleSingleSimCallLogic(phoneNumber, onDismiss)
    }

    private fun handleSingleSimCallLogic(phoneNumber: String, onDismiss: () -> Unit) {
        CallUtils.handleCall(
            context = context,
            number = phoneNumber,
            onShowSimSelection = { simAccounts, _ ->
                // Cập nhật SIM accounts nếu cần
                if (simAccounts.isNotEmpty()) {
                    _uiState.update { it.copy(simAccounts = simAccounts) }
                }
            },
            defaultSimIndex = context.baseConfig.useMainSIM
        )
        onDismiss()
    }

    private fun handleDefaultSimCallLogic(phoneNumber: String, onDismiss: () -> Unit) {
        // Gọi trực tiếp với SIM mặc định mà không hiển thị dialog
        val defaultSimIndex = context.baseConfig.useMainSIM?.toIntOrNull() ?: 0
        
        CallUtils.onSimChosen(
            context = context,
            simIndex = defaultSimIndex,
            setDefault = false, // Không thay đổi SIM mặc định
            pendingNumber = phoneNumber,
            onSaveDefault = { simIndexString ->
                // Không cần làm gì vì không thay đổi SIM mặc định
            },
            onDismiss = { 
                resetState()
                onDismiss()
            }
        )
    }

    // Mode 2: Chỉ cài đặt SIM mặc định
    fun showSetDefaultSimDialog() {
        loadSimAccounts()

        _uiState.update {
            it.copy(mode = CallUiMode.SET_DEFAULT_SIM)
        }
    }

    private fun handleCallLogic(phoneNumber: String) {
        CallUtils.handleCall(
            context = context,
            number = phoneNumber,
            onShowSimSelection = { simAccounts, _ ->
                if (simAccounts.isNotEmpty()) {
                    _uiState.update { it.copy(simAccounts = simAccounts) }
                }
            },
            defaultSimIndex = context.baseConfig.useMainSIM
        )

        if (state.value.simAccounts.size < 2) {
            viewModelScope.launch {
//                delay(100) // Đợi một chút để cuộc gọi được khởi tạo
                resetState()
            }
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

    fun setDefaultSim(simIndex: Int) {
        if(simIndex<0){
            context.baseConfig.useMainSIM = ""
        } else context.baseConfig.useMainSIM = simIndex.toString()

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

    fun hasDefaultSim(): Boolean {
        val defaultSim = context.baseConfig.useMainSIM
        Log.d("TEST","${!defaultSim.isNullOrEmpty() && defaultSim.isNotEmpty()}")
        return !defaultSim.isNullOrEmpty() && defaultSim.isNotEmpty()
    }

//    fun setPhoneNumber(phone: String) {
//        _uiState.update { it.copy(phoneNumber = phone,) }
//        callHandle(number = phone)
//    }
//
//    fun showSetDefaultSim(showSetDefaultSim: Boolean) {
//        _uiState.update { it.copy(showSetDefaultSim = showSetDefaultSim,) }
//    }
//
//    fun callHandle(number: String) {
//        CallUtils.handleCall(
//            context = context,
//            number = number,
//            onShowSimSelection = { simAccounts, phoneNumber ->
//                _uiState.update { it.copy(simAccounts = simAccounts) }
//                _uiState.update {
//                    it.copy(
//                        showSelectSim = true,
//                    )
//                }
//            },
//            defaultSimIndex = context.baseConfig.useMainSIM
//        )
//    }
//
//    fun onDialogShowSelectSimDismiss() {
//        _uiState.update { it.copy(showSelectSim = false) }
//    }
//
//    fun onDialogShowSetDefaultSimDismiss() {
//        _uiState.update { it.copy(showSetDefaultSim = false) }
//    }
//
//    fun onSimChosen(simIndex: Int, setDefault: Boolean, pendingNumber: String) {
//        CallUtils.onSimChosen(
//            context = context,
//            simIndex = simIndex,
//            setDefault = setDefault,
//            pendingNumber = pendingNumber,
//            onSaveDefault = { simIndexString ->
//                context.baseConfig.useMainSIM = simIndexString
//            },
//            onDismiss = { onDialogShowSelectSimDismiss() }
//        )
//    }
//
//    fun setDefaultSim(simIndex: Int) {
//        // Cài đặt sim mặc định mà không cần gọi điện
//        context.baseConfig.useMainSIM = simIndex.toString()
//        onDialogShowSelectSimDismiss()
//    }
//
//    fun getCurrentDefaultSimIndex(): Int {
//        val defaultSim = context.baseConfig.useMainSIM
//        return defaultSim?.toIntOrNull() ?: 0
//    }
//
//    fun showDefaultSimSelection() {
//        // Kiểm tra xem có nhiều SIM không
//        if (context.areMultipleSIMsAvailable()) {
//            // Luôn hiển thị dialog để user có thể chọn sim mặc định
//            val simAccounts = context.getSimInfo().sortedBy { it.id }
//            _uiState.update { it.copy(simAccounts = simAccounts) }
//            _uiState.update {
//                it.copy(
//                    showSelectSim = true,
//                )
//            }
//        } else {
//            // Chỉ có 1 SIM, tự động đặt làm mặc định
//            context.baseConfig.useMainSIM = "0" // SIM1
//        }
//    }
}
