package com.f19.auth.login_screen.create_name_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.CreateNameUseCase
import com.f19.model.request.CreateNameRequest
import com.f19.model.response.CreateNameResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateNameScreenState(
    val name: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class CreateNameViewModel @Inject constructor(
    private val createNameUseCase: CreateNameUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(CreateNameScreenState())
    val state = _state.asStateFlow()

    fun onNameChanged(newName: String) {
        _state.update { it.copy(name = newName.trim(), error = null) }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun createName(phoneNumber: String, sessionToken: String, transactionId: String, fullName: String, onSuccess: () -> Unit) {
        if (fullName.isBlank()) {
            _state.update { it.copy(error = "Vui lòng nhập tên") }
            println("Error: Name is blank")
            return
        }

        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val request = CreateNameRequest(
                phone = phoneNumber,
                transactionId = transactionId,
                sessionToken = sessionToken,
                fullName = fullName
            )
            println("Sending CreateName request: $request")
            createNameUseCase.execute(request)
                .onSuccess { response ->
                    println("API Success: code=${response.code}, message=${response.message}, success=${response.success}")
                    if (response.success) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = null,
                                successMessage = "Cập nhật tên thành công!"
                            )
                        }
                        println("Create name successful: userId=${response.data?.userId}, token=${response.data?.token}")
                        onSuccess()
                    } else {
                        println("API Error: code=${response.code}, message=${response.message}")
                        val userFriendlyError = response.message.takeIf { it != "Success" } ?: "Lỗi cập nhật tên (mã ${response.code})"
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = userFriendlyError,
                                successMessage = null
                            )
                        }
                    }
                }
                .onFailure { err ->
                    println("API Failure: ${err.message}")
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Lỗi cập nhật tên",
                            successMessage = null
                        )
                    }
                }
        }
    }
}