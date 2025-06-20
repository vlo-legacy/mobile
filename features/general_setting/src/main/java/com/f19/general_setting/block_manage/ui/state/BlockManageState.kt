package com.f19.general_setting.block_manage.ui.state

data class BlockManageState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)