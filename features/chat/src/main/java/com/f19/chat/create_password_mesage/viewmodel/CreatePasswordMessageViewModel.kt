package com.f19.chat.create_password_mesage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.chat.create_password_mesage.state.CreatePasswordMessageState
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePasswordMessageViewModel @Inject constructor(
    private val userSettingRepository: UserSettingLocalRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CreatePasswordMessageState())
    val state = _state.asStateFlow()

    init {
        loadLockStatus()
    }

    fun onKeyPressed(newValue: String) {
        println("onKeyPressed: newValue = $newValue")
        _state.update {
            if (newValue.length <= 4) {
                it.copy(password = newValue)
            } else {
                it
            }
        }
        println("state.password: ${_state.value.password}")
        if (_state.value.password.length == 4) {
            savePassword(_state.value.password)
        }
    }

    fun onBackspace() {
        _state.update {
            if (it.password.isNotEmpty())
                it.copy(password = it.password.dropLast(1))
            else it
        }
    }

    fun resetPassword() {
        _state.update { it.copy(password = "") }
    }

    fun loadLockStatus() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                // Giả sử gọi repo để check xem đã có thiết lập khóa hay chưa
//                val isLocked = userSettingRepository.isMessageLocked()
//                _state.update { it.copy(isLoading = false, isLocked = isLocked) }

                _state.update { it.copy(isLoading = false) } // Bỏ comment nếu chưa có logic
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
        }
    }

    fun savePassword(password: String) {
        viewModelScope.launch {
            try {
                // Giả sử lưu password dưới dạng mã hoá
//                userSettingRepository.setMessagePassword(password)
                _state.update { it.copy(isLocked = true) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }
}
