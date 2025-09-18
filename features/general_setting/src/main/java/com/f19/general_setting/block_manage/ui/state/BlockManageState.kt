package com.f19.general_setting.block_manage.ui.state

import com.f19.model.request.SubmitLoginRequest
import com.f19.model.response.SettingBlockEntity
import com.f19.model.response.SettingBlockResponse

data class BlockManageState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val settingBlockResponse: SettingBlockEntity? = null,
    val numberOfSerialBlock: Int = 0,
    val numberOfCountryBlock: Int = 0,
)