package com.f19.auth.create_name_screen.ui.state

import com.f19.model.response.CreateNameData

data class CreateNameScreenState(
    val name: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val createNameData: CreateNameData? = null // Lưu dữ liệu phản hồi từ API
)