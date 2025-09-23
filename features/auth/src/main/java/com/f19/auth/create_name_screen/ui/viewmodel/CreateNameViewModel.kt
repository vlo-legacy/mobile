package com.f19.auth.create_name_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.create_name_screen.ui.event.CreateNameScreenEvent
import com.f19.auth.create_name_screen.ui.state.CreateNameScreenState
import com.f19.common.utils.OryMessage
import com.f19.domain.usecase.user.impl.CreateNameUseCase
import com.f19.domain.usecase.user.impl.UpdateRegistrationFlowUseCase
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateNameViewModel @Inject constructor(
    private val createNameUseCase: UpdateRegistrationFlowUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(CreateNameScreenState())
    val state = _state.asStateFlow()

    fun onEvent(event: CreateNameScreenEvent) {
        when (event) {
            is CreateNameScreenEvent.NameChanged -> {
                _state.update { it.copy(name = event.name.trim(), error = null) }
            }

            is CreateNameScreenEvent.CompleteClicked -> {
                if (state.value.name.isBlank()) {
                    _state.update { it.copy(error = "Vui lòng nhập tên") }
                    return
                }
                _state.update { it.copy(isLoading = true, error = null, response = null) }
            }
        }
    }

    fun createName(phoneNumber: String,fullName: String,otp: String,flow: String,) {
        viewModelScope.launch {
            val createName = UpdateRegistrationFlowRequest(
                csrf_token = "",
                method = "code",
                phoneNumber = phoneNumber,
                code = otp,
                transient_payload = mapOf(
                    "full_name" to fullName
                ),
                flow = flow)
            createNameUseCase.execute(createName).onSuccess { resp ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            errorCode = resp.ui.messages.firstOrNull()?.id,
                            response = resp
                        )
                    }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = err.message ?: "Lỗi cập nhật tên",
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null) }
    }

    fun clearCreateNameData() {
        _state.update { it.copy(name = "") }
    }
}