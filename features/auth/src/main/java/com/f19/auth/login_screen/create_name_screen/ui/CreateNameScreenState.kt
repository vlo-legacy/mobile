package com.f19.auth.login_screen.create_name_screen.ui

data class CreateNameScreenState(
    val name: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)