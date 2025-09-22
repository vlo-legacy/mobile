package com.f19.call_ui_handle.view

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.f19.call_ui_handle.state.CallUiMode
import com.f19.call_ui_handle.viewmodel.CallUiViewModel
import com.f19.designsystem.components.dialog.SetDefaultSim

/**
 * Component xử lý UI cho cuộc gọi và chọn SIM
 * @param phoneNumber Số điện thoại cần gọi
 * @param onDismiss Callback khi đóng dialog
 * @param showSetDefaultSim Chỉ hiển thị dialog cài đặt SIM mặc định (không gọi)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallUiHandle(
    viewModel: CallUiViewModel = hiltViewModel(),
    phoneNumber: String = "",
    onDismiss: () -> Unit,
    showSetDefaultSim: Boolean = false
) {
    val state by viewModel.state.collectAsState()
    
    // Khởi tạo và xử lý logic cuộc gọi
    LaunchedEffect(phoneNumber, showSetDefaultSim) {
        when {
            // Chế độ chỉ cài đặt SIM mặc định
            showSetDefaultSim -> {
                viewModel.showSetDefaultSimDialog()
            }
            // Chế độ gọi điện
            phoneNumber.isNotEmpty() -> {
                viewModel.handleCall(phoneNumber, onDismiss)
            }
        }
    }

    // Hiển thị UI dựa trên state
    when (state.mode) {
        CallUiMode.CALL_WITH_SIM -> {
            // Dialog chọn SIM để gọi điện
            SetDefaultSim(
                simAccounts = state.simAccounts,
                phoneNumber = state.phoneNumber,
                currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
                fromCall = true,
                onDismiss = {
                    viewModel.dismiss()
                    onDismiss()
                },
                onSetDefaultOnly = { /* Không sử dụng trong mode này */ },
                onConfirm = { simIndex, setAsDefault ->
                    viewModel.onSimChosen(simIndex, setAsDefault, state.phoneNumber)
                    onDismiss()
                }
            )
        }

        CallUiMode.SET_DEFAULT_SIM -> {
            // Dialog chỉ cài đặt SIM mặc định
            SetDefaultSim(
                simAccounts = state.simAccounts,
                phoneNumber = "", // Không có số điện thoại khi chỉ cài đặt
                currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
                fromCall = false,
                onDismiss = {
                    viewModel.dismiss()
                    onDismiss()
                },
                onSetDefaultOnly = { simIndex ->
                    viewModel.setDefaultSim(simIndex)
                    onDismiss()
                },
                onConfirm = null // Không có callback confirm trong mode này
            )
        }

        CallUiMode.NONE -> {
            // Không hiển thị UI nào
        }
    }
}
