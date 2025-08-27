package com.f19.call_ui_handle.view

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.f19.call_ui_handle.view.widget.SimSelectionDialog
import com.f19.call_ui_handle.viewmodel.CallUiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallUiHandle(
    viewModel: CallUiViewModel = hiltViewModel(),
    phoneNumber: String = "",
    onDismiss: (() -> Unit)? = null
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty()) {
            viewModel.setPhoneNumber(phoneNumber)
        } else {
            // Nếu không có phoneNumber, hiển thị dialog cài đặt sim mặc định
            // chỉ khi chưa có sim mặc định được đặt
            viewModel.showDefaultSimSelection()
        }
    }
    if (state.showSelectSim == true) {
        SimSelectionDialog(
            simAccounts = state.simAccounts,
            phoneNumber = phoneNumber,
            currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
            onDismiss = {
                viewModel.onDialogDismiss()
                onDismiss?.invoke()
            },
            onConfirm = { sim, setDefault ->
                viewModel.onSimChosen(sim, setDefault, phoneNumber)
                onDismiss?.invoke()
            },
            onSetDefaultOnly = if (phoneNumber.isEmpty()) { simIndex ->
                viewModel.setDefaultSim(simIndex)
                onDismiss?.invoke()
            } else null,
        )
    }
}