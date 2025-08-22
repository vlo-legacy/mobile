package com.f19.call_ui_handle.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.helpers.CallUtils
import com.f19.call_ui_handle.state.CallUiHandleState
import com.f19.domain.usecase.call.ViewProfileUseCase
import com.f19.domain.usecase.contact.CreateFavoriteContactUseCase
import com.f19.domain.usecase.contact.CreateNotSpamFeedbackUseCase
import com.f19.domain.usecase.contact.GetBlockedContactsUseCase
import com.f19.domain.usecase.contact.GetPhoneReportCountUseCase
import com.f19.domain.usecase.contact.RemoveFavoriteContactUseCase
import com.f19.domain.usecase.contact.SetGivenNameUseCase
import com.f19.local.repository.CallLogRepository
import com.f19.local.repository.FavoriteContactLocalRepository
import com.f19.view_profile.ui.state.ViewProfileScreenState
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
        _uiState.update { it.copy(phoneNumber = phone) }
        callHandle(number = phone)
//        if(context.isDefaultDialer()){
//
//        }
//        callHandle(phone)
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
}
