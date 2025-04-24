package com.f19.auth.sign_up_screen.sign_up.ui.viewmodel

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

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _rePassword = MutableStateFlow("")
    val rePassword: StateFlow<String> = _rePassword

    // trạng thái validation đơn giản cho nút SignUp
    val isFormValid: StateFlow<Boolean> = combine(
        phoneNumber, password, rePassword
    ) { phone, pass, rePass ->
        phone.isNotBlank() && pass.length >= 6 && pass == rePass
    }.stateIn(viewModelScope, SharingStarted.Lazily, false)

    // 3. StateFlow để giữ trạng thái register
    private val _signUpState = MutableStateFlow<SignUpState>(SignUpState.Idle)
    val signUpState: StateFlow<SignUpState> = _signUpState

    fun onPhoneNumberChange(value: String) {
        _phoneNumber.value = value
    }

    fun onPasswordChange(value: String) {
        _password.value = value
    }

    fun onRePasswordChange(value: String) {
        _rePassword.value = value
    }

    // 4. Hàm gọi API
    fun register() {
        // if form chưa valid, bạn có thể báo lỗi hoặc return sớm
        if (!isFormValid.value) {
            _signUpState.value = SignUpState.Error("Thông tin chưa hợp lệ")
            return
        }

        viewModelScope.launch {
            _signUpState.value = SignUpState.Loading

            // Tạo request từ state hiện tại
            val request = RegisterRequest(
                phone = phoneNumber.value,
                password = password.value,
                confirmPassword= rePassword.value
            )

            registerUseCase.execute(request)
                .onSuccess { resp ->
                    _signUpState.value = SignUpState.Success(resp)
                }
                .onFailure { err ->
                    _signUpState.value = SignUpState.Error(err.message ?: "Lỗi không xác định")
                }
        }
    }
}