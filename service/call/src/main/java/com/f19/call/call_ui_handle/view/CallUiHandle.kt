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
            if (state.simAccounts.size < 2) {
                // Máy chỉ có 1 SIM hoặc không có SIM nào
                viewModel.mainSimCall(phoneNumber, onDismiss)
            } else {
                // Máy có nhiều SIM - kiểm tra xem đã có SIM mặc định chưa
                if (viewModel.hasDefaultSim()) {
                    // Đã có SIM mặc định, gọi trực tiếp
                    viewModel.callWithDefaultSim(phoneNumber, onDismiss)
                } else {
                    // Chưa có SIM mặc định, hiển thị dialog chọn SIM
                    viewModel.initiateCall(phoneNumber)
                }
            }
        }
    }

    // Hiển thị UI dựa trên mode
    when (state.mode) {
        CallUiMode.CALL_WITH_SIM -> {
            // Chỉ hiển thị dialog chọn SIM khi có nhiều SIM
            if (state.simAccounts.size >= 2) {
                SimSelectionDialog(
                    simAccounts = state.simAccounts,
                    phoneNumber = state.phoneNumber,
                    currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
                    onDismiss = {
                        viewModel.dismiss()
                        onDismiss()
                    },
                    onConfirm = { sim, setDefault ->
                        viewModel.onSimChosen(sim, setDefault, state.phoneNumber)
                        onDismiss()
                    },
                    onSetDefaultOnly = if (state.phoneNumber.isEmpty()) { simIndex ->
                        viewModel.setDefaultSim(simIndex)
                        onDismiss()
                    } else null,
                )
            }else {
                // Khi chỉ có 1 SIM, logic đã được xử lý trong ViewModel.mainSimCall()
                // Không cần hiển thị gì thêm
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
            )
        }

        CallUiMode.NONE -> {
            // Không hiển thị gì
        }
    }
}


//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun CallUiHandle(
//    viewModel: CallUiViewModel = hiltViewModel(),
//    phoneNumber: String = "",
//    onDismiss: (() -> Unit),
//    showSetDefaultSim: Boolean =false
//) {
//    val state by viewModel.state.collectAsState()
//    LaunchedEffect(phoneNumber) {
//        if (phoneNumber.isNotEmpty()) {
//            viewModel.setPhoneNumber(phoneNumber)
//        }
//    }
//    LaunchedEffect(showSetDefaultSim) {
//        viewModel.showSetDefaultSim(showSetDefaultSim)
//    }
//    if (state.showSelectSim == true) {
//        SimSelectionDialog(
//            simAccounts = state.simAccounts,
//            phoneNumber = phoneNumber,
//            currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
//            onDismiss = {
//                viewModel.onDialogShowSelectSimDismiss()
//                onDismiss()
//            },
//            onConfirm = { sim, setDefault ->
//                viewModel.onSimChosen(sim, setDefault, phoneNumber)
//                onDismiss()
//            },
//            onSetDefaultOnly = if (phoneNumber.isEmpty()) { simIndex ->
//                viewModel.setDefaultSim(simIndex)
//                onDismiss()
//            } else null,
//        )
//    }
//
//    if(state.showSetDefaultSim==true){
//        SetDefaultSim(
//            simAccounts = state.simAccounts,
//            phoneNumber = phoneNumber,
//            currentDefaultSim = viewModel.getCurrentDefaultSimIndex(),
//            onDismiss = {
//                viewModel.onDialogShowSetDefaultSimDismiss()
//                onDismiss?.invoke()
//            },
//            onSetDefaultOnly ={ simIndex ->
//                viewModel.setDefaultSim(simIndex)
//                onDismiss?.invoke()
//            },
//        )
//    }
//}