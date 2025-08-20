package com.f19.general_setting.setting.ui.state

import com.f19.model.response.ContactRequestData
import com.f19.model.response.GetContactRequestResponse
import com.f19.model.response.UserProfileResponse

data class GeneralSettingState(
    val isLoading: Boolean = false,
    val userProfileResponse: UserProfileResponse? = null,// Trạng thái loading
    val error: String? = null,              // Thông báo lỗi
    val successMessage: String? = null,     // Thông báo thành công
    val isLogoutConfirmed: Boolean = false,
    val contactRequestResponse: ContactRequestData? = null // Lưu data contact request
)