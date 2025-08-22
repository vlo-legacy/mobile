package com.f19.auth.create_name_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.create_name_screen.ui.event.CreateNameScreenEvent
import com.f19.auth.create_name_screen.ui.state.CreateNameScreenState
import com.f19.common.utils.OryMessage
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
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
    private val createNameUseCase2: UpdateRegistrationFlowUseCase,
    private val createNameUseCase: CreateNameUseCase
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
                _state.update { it.copy(isLoading = true, error = null) }
            }
        }
    }

    fun createName(phoneNumber: String, idCreate: String, fullName: String) {
        viewModelScope.launch {
            val request = CreateNameRequest(
                phoneNumber = phoneNumber, idCreate = idCreate, fullName = fullName
            )
            createNameUseCase.execute(request).onSuccess { response ->
                    if (response.code == 200) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = null,
                                successMessage = "Đăng ký thành công",
                                code = 200
                            )
                        }
                    } else {
                        val userFriendlyError = "Lỗi cập nhật tên2"
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = userFriendlyError,
                                successMessage = null,
                                code = null
                            )
                        }
                    }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Lỗi cập nhật tên1",
                            successMessage = null,
                            code = null
                        )
                    }
                }
        }
    }
    fun createName2(phoneNumber: String,fullName: String,otp: String,flow: String,) {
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
            createNameUseCase2.execute(createName).onSuccess { response ->
                if (response.code == 200) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            successMessage = "Đăng ký thành công",
                            code = 200
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = OryMessage.getErrorMessage(response.id ?: 0.0),
                            successMessage = null,
                            code = null
                        )
                    }
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = err.message ?: "Lỗi cập nhật tên4",
                        successMessage = null,
                        code = null
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun clearCreateNameData() {
        _state.update { it.copy(code = null, successMessage = null) }
    }
}