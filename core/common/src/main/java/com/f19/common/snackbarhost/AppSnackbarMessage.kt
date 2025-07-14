package com.f19.common.snackbarhost

sealed class AppSnackbarMessage(
    val message: String
) {
    data class Error(
        val errorText: String,
        val retryAction: (() -> Unit)? = null
    ) : AppSnackbarMessage(errorText)
    data class Success(val successText: String) : AppSnackbarMessage(successText)
    data class Info(val infoText: String)       : AppSnackbarMessage(infoText)
}
