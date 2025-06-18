package com.f19.auth.create_name_screen.ui.state


data class CreateNameScreenState(
    val name: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val code: Int? = null // Lưu dữ liệu phản hồi từ API
)