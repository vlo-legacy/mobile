package com.f19.auth.sign_up_screen.sign_up.ui.viewmodel

import com.f19.model.response.RegisterResponse

data class SignUpState (
    val isLoading : Boolean =false,
    val error : String?=null,
    val status : String?=null,
    val responseData : RegisterResponse?=null,
    val phoneNumber : String="",
    val password : String="",
    val rePassword : String="",
    val agreed:Boolean=false,
    val showTerms:Boolean=false
)