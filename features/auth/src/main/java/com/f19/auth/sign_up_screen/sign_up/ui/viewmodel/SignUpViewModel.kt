package com.f19.auth.sign_up_screen.sign_up.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.usecase.user.RegisterUserUseCase
import com.f19.model.request.RegisterRequest
import com.f19.model.response.RegisterResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import perfetto.protos.UiState
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val registerUseCase: RegisterUserUseCase
) : ViewModel() {

//    private val _state = mutableStateOf(SignUpState())
//    val state: State<SignUpState> = _state

    private val _state = MutableStateFlow(SignUpState())
    val state: StateFlow<SignUpState> = _state

    fun onPhoneChange(value: String) {
        _state.value = _state.value.copy(phoneNumber = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    fun onRePasswordChange(value: String) {
        _state.value = _state.value.copy(rePassword = value, error = null)
    }

    fun onToggleAgree() {
        _state.value = _state.value.copy(agreed = !_state.value.agreed)
    }

    fun onToggleTerms(show: Boolean) {
        _state.value = _state.value.copy(showTerms = show)
    }

    fun register(onSuccess: () -> Unit) {
        val state = _state.value
        if (!state.agreed) {
            _state.value = state.copy(error = "Bạn phải đồng ý điều khoản")
            return
        }
        if (state.password != state.rePassword) {
            _state.value = state.copy(error = "Mật khẩu không khớp")
            return
        }
        _state.value = state.copy(isLoading = true, error = null)
        viewModelScope.launch {
            _state.value = SignUpState(isLoading = true)

            // Tạo request từ state hiện tại
            val request = RegisterRequest(
                phone = state.phoneNumber.toString(),
                password = state.password,
                confirmPassword= state.rePassword,
                fcmToken = "test",
                platform = "ANDROID",
            )

            registerUseCase.execute(request)
                .onSuccess { resp ->
                    _state.value = _state.value.copy(error=null, status = "200", responseData = resp)
                    onSuccess()
                }
                .onFailure { err ->
                    _state.value = _state.value.copy(error=err.message ?: "Lỗi không xác định")
                }
        }
    }
}