package com.f19.auth.login_screen.create_name_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class CreateNameScreenState(
    val name: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class CreateNameViewModel @Inject constructor() : ViewModel() {
    private val _state = MutableStateFlow(CreateNameScreenState())
    val state = _state.asStateFlow()

    fun onNameChanged(newName: String) {
        _state.update { it.copy(name = newName, error = null) }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun updateName(onSuccess: () -> Unit) {
        val name = _state.value.name.trim()
        if (name.isEmpty()) {
            _state.update { it.copy(error = "Vui lòng nhập tên") }
            return
        }

        // Giả lập quá trình cập nhật (không gọi API)
        _state.update { it.copy(isLoading = true, error = null) }
        // Giả lập thành công
        _state.update {
            it.copy(
                isLoading = false,
                error = null,
                successMessage = "Cập nhật tên thành công!"
            )
        }
        onSuccess()
    }
}