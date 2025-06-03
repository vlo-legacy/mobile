package com.f19.auth.login_screen.check_otp_screen.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.auth.login_screen.check_otp_screen.ui.state.OtpCheckScreenState
import com.f19.designsystem.components.otpview.OtpAction
import com.f19.domain.usecase.user.RegisterUseCase
import com.f19.domain.usecase.user.ResendOtpUseCase
import com.f19.domain.usecase.user.VerifyOtpUseCase
import com.f19.model.request.LoginRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpCheckViewModel @Inject constructor(
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val registerUseCase: RegisterUseCase,
    private val resendOtpUseCase: ResendOtpUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(OtpCheckScreenState())
    val state = _state.asStateFlow()

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    fun onAction(action: OtpAction) {
        when (action) {
            is OtpAction.OnChangeFieldFocused -> {
                _state.update { it.copy(focusedIndex = action.index) }
            }
            is OtpAction.OnEnterNumber -> {
                enterNumber(action.number, action.index)
            }
            OtpAction.OnKeyboardBack -> {
                val previousIndex = getPreviousFocusedIndex(state.value.focusedIndex)
                _state.update {
                    it.copy(
                        code = it.code.mapIndexed { index, number ->
                            if (index == previousIndex) null else number
                        },
                        focusedIndex = previousIndex
                    )
                }
            }
        }
    }

    fun resendOtp(phoneNumber: String, transactionId: String?, onSuccess: (Boolean) -> Unit) {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            delay(3000) // Đợi 3 giây trước khi gọi API
            val request = LoginRequest(
                phone = phoneNumber,
                oldTransactionId = transactionId
            )
            println("Sending RESEND OTP request: $request")
            resendOtpUseCase.execute(request)
                .onSuccess { resp ->
                    println("API Success: ${resp.message}, data=${resp.data}")
                    if (resp.success) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = null,
                                successMessage = "Gửi lại mã OTP thành công!",
                                status = resp.code.toString(),
                                verifyOtpData = resp.data
                            )
                        }
                        println("Calling onSuccess for RESEND OTP with true")
                        onSuccess(true)
                    } else {
                        println("Error: ${resp.message}")
                        val userFriendlyError = resp.message
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = userFriendlyError,
                                successMessage = null,
                                status = resp.code.toString(),
                                verifyOtpData = resp.data
                            )
                        }
                        onSuccess(false)
                    }
                }
                .onFailure { err ->
                    println("API Failure: ${err.message}")
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Lỗi gửi lại mã OTP",
                            status = null
                        )
                    }
                    onSuccess(false)
                }
        }
    }

    fun verifyOtp(phoneNumber: String, step: String, transactionId: String?, onSuccess: () -> Unit) {
        val state = _state.value
        val otpCode = state.code.joinToString("") { it?.toString() ?: "" }
        if (otpCode.length != 5) {
            _state.update { it.copy(error = "Vui lòng nhập đủ 5 chữ số OTP") }
            println("Error: OTP length is ${otpCode.length}")
            return
        }

        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (step) {
                "LOGIN" -> {
                    val request = LoginRequest(
                        phone = phoneNumber,
                        otp = otpCode,
                        transactionId = transactionId
                    )
                    println("Sending LOGIN request: $request")
                    verifyOtpUseCase.execute(request)
                        .onSuccess { resp ->
                            println("API Success: ${resp.message}, data=${resp.data}")
                            if (resp.success) {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = null,
                                        successMessage = "Đăng nhập thành công!",
                                        status = resp.code.toString(),
                                        verifyOtpData = resp.data
                                    )
                                }
                                println("Calling onSuccess for LOGIN")
                                onSuccess()
                            } else {
                                println("Error: ${resp.message}")
                                val userFriendlyError = resp.message
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = userFriendlyError,
                                        successMessage = null,
                                        status = resp.code.toString(),
                                        verifyOtpData = resp.data
                                    )
                                }

                            }
                        }
                        .onFailure { err ->
                            println("API Failure: ${err.message}")
                             _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.message ?: "Lỗi xác thực OTP",
                                    status = null
                                )
                            }
                        }
                }
                "REGISTER" -> {
                    val request = LoginRequest(
                        phone = phoneNumber,
                        otp = otpCode,
                        transactionId = transactionId
                    )
                    println("Sending REGISTER request: $request")
                    registerUseCase.execute(request)
                        .onSuccess { resp ->
                            println("API Success: ${resp.message}, data=${resp.data}")
                            if (resp.success) {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = null,
                                        successMessage = "Đăng ký thành công!",
                                        status = resp.code.toString(),
                                        verifyOtpData = resp.data
                                    )
                                }
                                println("Calling onSuccess for REGISTER")
                                println("Đăng ký thành ${resp.data}")
                                onSuccess()
                            } else {
                                println("Error: ${resp.message}")
                                val userFriendlyError = resp.message
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = userFriendlyError,
                                        successMessage = null,
                                        status = resp.code.toString(),
                                        verifyOtpData = resp.data
                                    )
                                }
                            }
                        }
                        .onFailure { err ->
                            println("API Failure: ${err.message}")
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = err.message ?: "Lỗi đăng ký",
                                    status = null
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

    private fun enterNumber(number: Int?, index: Int) {
        val newCode = state.value.code.mapIndexed { currentIndex, currentNumber ->
            if (currentIndex == index) number else currentNumber
        }
        val wasNumberRemoved = number == null
        _state.update {
            it.copy(
                code = newCode,
                focusedIndex = if (wasNumberRemoved || it.code.getOrNull(index) != null) {
                    it.focusedIndex
                } else {
                    getNextFocusedTextFieldIndex(
                        currentCode = it.code,
                        currentFocusedIndex = it.focusedIndex
                    )
                },
                isValid = if (newCode.none { it == null }) {
                    newCode.joinToString("") == "0000"
                } else null
            )
        }
    }

    private fun getPreviousFocusedIndex(currentIndex: Int?): Int? {
        return currentIndex?.minus(1)?.coerceAtLeast(0)
    }

    private fun getNextFocusedTextFieldIndex(
        currentCode: List<Int?>,
        currentFocusedIndex: Int?
    ): Int? {
        if (currentFocusedIndex == null) {
            return null
        }

        if (currentFocusedIndex == 4) {
            return currentFocusedIndex
        }

        return getFirstEmptyFieldIndexAfterFocusedIndex(
            code = currentCode,
            currentFocusedIndex = currentFocusedIndex
        )
    }

    private fun getFirstEmptyFieldIndexAfterFocusedIndex(
        code: List<Int?>,
        currentFocusedIndex: Int
    ): Int {
        code.forEachIndexed { index, number ->
            if (index <= currentFocusedIndex) {
                return@forEachIndexed
            }
            if (number == null) {
                return index
            }
        }
        return currentFocusedIndex
    }
}