package com.f19.general_setting.list_block.ui.state

data class ListBlockState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)