package com.f19.auth.check_otp_screen.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.check_otp_screen.ui.event.OtpCheckScreenEvent
import com.f19.auth.check_otp_screen.ui.state.OtpCheckScreenState
import com.f19.domain.usecase.user.SubmitLoginFlowUseCase
import com.f19.domain.usecase.user.UpdateRegistrationFlowUseCase
import com.f19.model.request.LoginRequest
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.request.UpdateRegistrationFlowRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpCheckViewModel @Inject constructor(
    private val updateRegistrationFlowUseCase: UpdateRegistrationFlowUseCase,
    private val submitLoginFlowUseCase: SubmitLoginFlowUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(OtpCheckScreenState())
    val state = _state.asStateFlow()

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun clearVerifyOtpData() {
        _state.update { it.copy(verifyOtpData = null, successMessage = null) }
    }

    fun onEvent(event: OtpCheckScreenEvent) {
        when (event) {
            is OtpCheckScreenEvent.OtpDigitChanged -> {
                val newCode = state.value.code.mapIndexed { index, currentDigit ->
                    if (index == event.index) event.digit else currentDigit
                }
                val nextIndex = if (event.digit != null && event.index < 4) {
                    getFirstEmptyFieldIndexAfter(event.index, newCode) ?: event.index
                } else {
                    event.index
                }
                _state.update {
                    it.copy(
                        code = newCode,
                        focusedIndex = nextIndex,
                        isContinueEnabled = newCode.none { it == null }
                    )
                }
            }
            is OtpCheckScreenEvent.FocusChanged -> {
                _state.update { it.copy(focusedIndex = event.index) }
            }
            OtpCheckScreenEvent.KeyboardBackPressed -> {
                val currentIndex = state.value.focusedIndex ?: return
                val previousIndex = if (currentIndex > 0) currentIndex - 1 else 0
                val newCode = state.value.code.mapIndexed { index, digit ->
                    if (index == currentIndex) null else digit
                }
                _state.update {
                    it.copy(
                        code = newCode,
                        focusedIndex = previousIndex,
                        isContinueEnabled = newCode.none { it == null }
                    )
                }
            }
            is OtpCheckScreenEvent.ConfirmClicked -> {
                val otpCode = state.value.code.joinToString("") { it?.toString() ?: "" }
                if (otpCode.length != 5) {
                    _state.update { it.copy(error = "Vui lòng nhập đủ 5 chữ số OTP") }
                    return
                }
                // Lưu tạm thông tin để sử dụng trong hàm verifyOtp
                _state.update { it.copy(isLoading = true, error = null) }
            }
            is OtpCheckScreenEvent.ResendOtpClicked -> {
                _state.update { it.copy(isLoading = true, error = null) }
            }
        }
    }

    fun verifyOtp(phoneNumber: String, step: String, flow: String?, onSuccess: () -> Unit) {
        val otpCode = state.value.code.joinToString("") { it?.toString() ?: "" }
        viewModelScope.launch {
            when (step) {
                "LOGIN" -> {
                    val submitLoginRequest = SubmitLoginRequest(
                        csrf_token = "",
                        method = "code",
                        identifier = phoneNumber,
                        code = otpCode,
                        transient_payload = emptyMap(),
                        flow = flow?:""
                    )
                    submitLoginFlowUseCase.execute(submitLoginRequest)
                        .onSuccess { resp ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    checkOtpLoginResponse = resp,
                                    successMessage = if (resp.code == 200) "Xác thực OTP thành công!" else null,
                                )
                            }
                            if (resp.code == 200) {
                                onSuccess() // Gọi callback để điều hướng
                            }
                        }
                        .onFailure { err ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.message ?: "Lỗi xác thực OTP",
                                    successMessage = null
                                )
                            }
                        }
                }
                "REGISTER" -> {
                    val updateRegistrationFlowRequest = UpdateRegistrationFlowRequest(
                        csrf_token = "",
                        method = "code",
                        phoneNumber = phoneNumber,
                        code = otpCode,
                        transient_payload = emptyMap(),
                        flow = flow?:""
                    )

                    updateRegistrationFlowUseCase.execute(updateRegistrationFlowRequest)
                        .onSuccess { response ->
                            Log.e("CheckPhoneVM", response.toString())
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    checkOtpResponse = response,
                                    successMessage = if (response.code == 200) "Xác thực OTP thành công!" else null,
                                )
                            }
                            if (response.code == 200) {
                                onSuccess() // Gọi callback để điều hướng
                            }
                        }
                        .onFailure { err ->
                            Log.e("CheckPhoneVM", "Submit login failed", err)
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = "Sai otp or lỗi"
                                )
                            }
                        }
                }
                else -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Step không hợp lệ: $step",
                            successMessage = null
                        )
                    }
                }
            }
        }
    }

    fun resendOtp(phoneNumber: String, step: String, flow: String?, onSuccess: (Boolean) -> Unit) {
        when (step) {
            "LOGIN" -> {
                        viewModelScope.launch {
                            val submitLoginRequest = SubmitLoginRequest(
                                csrf_token = "",
                                method = "code",
                                identifier = phoneNumber,
                                code = "",
                                transient_payload = emptyMap(),
                                flow = flow?:"",
                                resend = "code"
                            )
                            submitLoginFlowUseCase.execute(submitLoginRequest)
                .onSuccess { resp ->
                    if (resp.code==200) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = null,
                                successMessage = "Gửi lại mã OTP thành công!"
                            )
                        }
                        onSuccess(true)
                    } else {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = resp.message ?: "Gửi lại OTP thất bại",
                                successMessage = null
                            )
                        }
                        onSuccess(false)
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Lỗi gửi lại mã OTP",
                            successMessage = null
                        )
                    }
                    onSuccess(false)
                }
        }
                val submitLoginRequest = SubmitLoginRequest(
                    csrf_token = "",
                    method = "code",
                    identifier = phoneNumber,
                    code = "",
                    transient_payload = emptyMap(),
                    flow = flow?:"",
                    resend = "code"
                )
            }
            "REGISTER" -> {
                viewModelScope.launch {
                    val updateRegistrationFlowRequest = UpdateRegistrationFlowRequest(
                        csrf_token = "",
                        method = "code",
                        phoneNumber = phoneNumber,
                        code = "",
                        transient_payload = emptyMap(),
                        resend = "code",
                        flow = flow?:""
                    )
                    updateRegistrationFlowUseCase.execute(updateRegistrationFlowRequest)
                        .onSuccess { resp ->
                            if (resp.code==200) {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = null,
                                        successMessage = "Gửi lại mã OTP thành công!"
                                    )
                                }
                                onSuccess(true)
                            } else {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = resp.message ?: "Gửi lại OTP thất bại",
                                        successMessage = null
                                    )
                                }
                                onSuccess(false)
                            }
                        }
                        .onFailure { err ->
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.message ?: "Lỗi gửi lại mã OTP",
                                    successMessage = null
                                )
                            }
                            onSuccess(false)
                        }
                }
            }
        }



//        viewModelScope.launch {
//            val request = LoginRequest(
//                phone = phoneNumber,
//                oldTransactionId = transactionId
//            )
//            resendOtpUseCase.execute(request)
//                .onSuccess { resp ->
//                    if (resp.success) {
//                        _state.update {
//                            it.copy(
//                                isLoading = false,
//                                error = null,
//                                successMessage = "Gửi lại mã OTP thành công!"
//                                // Loại bỏ: verifyOtpData = resp.data
//                            )
//                        }
//                        onSuccess(true)
//                    } else {
//                        _state.update {
//                            it.copy(
//                                isLoading = false,
//                                error = resp.message ?: "Gửi lại OTP thất bại",
//                                successMessage = null
//                            )
//                        }
//                        onSuccess(false)
//                    }
//                }
//                .onFailure { err ->
//                    _state.update {
//                        it.copy(
//                            isLoading = false,
//                            error = err.message ?: "Lỗi gửi lại mã OTP",
//                            successMessage = null
//                        )
//                    }
//                    onSuccess(false)
//                }
//        }
    }

    private fun getFirstEmptyFieldIndexAfter(currentIndex: Int, code: List<Int?>): Int? {
        for (i in (currentIndex + 1)..4) {
            if (code[i] == null) return i
        }
        return null
    }
}