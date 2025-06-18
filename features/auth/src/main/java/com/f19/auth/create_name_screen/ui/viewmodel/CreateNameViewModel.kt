package com.f19.auth.create_name_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.create_name_screen.ui.event.CreateNameScreenEvent
import com.f19.auth.create_name_screen.ui.state.CreateNameScreenState
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.model.request.CreateNameRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateNameViewModel @Inject constructor(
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
                phoneNumber = phoneNumber,
                idCreate = idCreate,
                fullName = fullName
            )
            createNameUseCase.execute(request)
                .onSuccess { response ->
                    if (response.code==200) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = null,
                                successMessage = "Đăng ký thành công",
                                createNameData = response.data
                            )
                        }
                    } else {
                        val userFriendlyError = "Lỗi cập nhật tên"
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = userFriendlyError,
                                successMessage = null,
                                createNameData = null
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Lỗi cập nhật tên",
                            successMessage = null,
                            createNameData = null
                        )
                    }
                }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun clearCreateNameData() {
        _state.update { it.copy(createNameData = null, successMessage = null) }
    }
}