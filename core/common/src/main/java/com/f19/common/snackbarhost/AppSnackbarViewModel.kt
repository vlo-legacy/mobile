package com.f19.common.snackbarhost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class AppSnackbarViewModel : ViewModel() {
    private val _snackbarChannel = Channel<AppSnackbarMessage>()
    val snackbarFlow = _snackbarChannel.receiveAsFlow()

    fun showError(message: String) = show(AppSnackbarMessage.Error(message))
    fun showError(message: String, retryAction: () -> Unit) =
        show(AppSnackbarMessage.Error(message, retryAction))

    fun showSuccess(message: String) = show(AppSnackbarMessage.Success(message))
    fun showInfo(message: String)    = show(AppSnackbarMessage.Info(message))

    private fun show(msg: AppSnackbarMessage) {
        viewModelScope.launch {
            _snackbarChannel.send(msg)
        }
    }
}
