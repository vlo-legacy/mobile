package com.f19.call_ui_handle.view.widget

import androidx.compose.runtime.Composable
import com.f19.model.SIMInfo
import com.f19.designsystem.components.dialog.SimSelectionDialog as CommonSimSelectionDialog

/**
 * Wrapper cho SimSelectionDialog chung
 * Sử dụng component chung từ designsystem
 */
@Composable
fun SimSelectionDialog(
    simAccounts: List<SIMInfo>,
    phoneNumber: String,
    currentDefaultSim: Int,
    onDismiss: () -> Unit,
    onConfirm: (chosenSim: Int, setDefault: Boolean) -> Unit,
    onSetDefaultOnly: ((simIndex: Int) -> Unit)? = null,
) {
    CommonSimSelectionDialog(
        simAccounts = simAccounts,
        phoneNumber = phoneNumber,
        currentDefaultSim = currentDefaultSim,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
        onSetDefaultOnly = onSetDefaultOnly,
    )
}
