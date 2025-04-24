package com.f19.auth.sign_up_screen.sign_up.ui.viewmodel

import com.f19.model.response.RegisterResponse

sealed class SignUpState {
    object Idle : SignUpState()
    object Loading : SignUpState()
    data class Success(val data: RegisterResponse) : SignUpState()
    data class Error(val message: String) : SignUpState()
}