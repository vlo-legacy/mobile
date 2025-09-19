package com.f19.call_ui_handle.view

import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.call.extensions.baseConfig
import com.f19.call_ui_handle.state.CallUiMode
import com.f19.call_ui_handle.view.widget.SimSelectionDialog
import com.f19.call_ui_handle.viewmodel.CallUiViewModel
import com.f19.designsystem.components.dialog.SetDefaultSim
import kotlinx.coroutines.delay

// CallUiHandle.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallUiHandle(
    viewModel: CallUiViewModel = hiltViewModel(),
    phoneNumber: String = "",
    onDismiss: (() -> Unit),
    showSetDefaultSim: Boolean = false
) {
    val state by viewModel.state.collectAsState()
    // Xử lý mode dựa trên props
    LaunchedEffect(showSetDefaultSim) {
        if (showSetDefaultSim) {
            viewModel.showSetDefaultSimDialog()
        }
    }

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty() && !showSetDefaultSim) {
            // Kiểm tra số lượng SIM để quyết định logic xử lý
            if (viewModel.checkNumberOfSim() < 2) {
                // Máy chỉ có 1 SIM hoặc không có SIM nào
                viewModel.mainSimCall(phoneNumber, onDismiss)
            } else {
                // Máy có nhiều SIM - kiểm tra xem đã có SIM mặc định chưa
                if (viewModel.hasDefaultSim()) {
                    // Đã có SIM mặc định, gọi trực tiếp
                    viewModel.callWithDefaultSim(phoneNumber, onDismiss)
                } else {
                    // Chưa có SIM mặc định, hiển thị dialog chọn SIM
                    viewModel.initiateCall(phoneNumber, onDismiss)
                }
            }
        }
    }

    // Hiển thị UI dựa trên mode
    when (state.mode) {
        CallUiMode.CALL_WITH_SIM -> {
            if (state.simAccounts.size >= 2) {
                SetDefaultSim(
                    simAccounts = state.simAccounts,
                    phoneNumber = state.phoneNumber,
                    currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
                    onDismiss = {
                        viewModel.dismiss()
                        onDismiss()
                    },
                    onSetDefaultOnly = {},
                    fromCall = true,
                    onConfirm = {sim, setDefault ->
                        viewModel.onSimChosen(sim, setDefault, state.phoneNumber)
                        onDismiss()
                    }
                )
            }else {

            }
        }

        CallUiMode.SET_DEFAULT_SIM -> {
            SetDefaultSim(
                simAccounts = state.simAccounts,
                phoneNumber = state.phoneNumber,
                currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
                onDismiss = {
                    viewModel.dismiss()
                    onDismiss()
                },
                onSetDefaultOnly = { simIndex ->
                    viewModel.setDefaultSim(simIndex)
                    onDismiss()
                },
                onConfirm = null,
            )
        }

        CallUiMode.NONE -> {
            // Không hiển thị gì
        }
    }
}
