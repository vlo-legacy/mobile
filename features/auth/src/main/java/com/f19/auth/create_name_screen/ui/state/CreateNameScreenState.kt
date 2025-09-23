package com.f19.auth.create_name_screen.ui.state

import com.f19.model.response.SendOtpDomainEntity

data class CreateNameScreenState(
    val name: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val errorCode: Int? = null,
    val response: SendOtpDomainEntity? = null
)