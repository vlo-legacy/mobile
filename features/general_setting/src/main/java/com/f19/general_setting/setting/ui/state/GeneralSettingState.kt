package com.f19.general_setting.setting.ui.state

import com.f19.model.response.UserProfileDataDomainEntity
import com.f19.model.response.UserProfileDomainEntity
import com.f19.model.response.UserProfileResponse

data class GeneralSettingState(
    val isLoading: Boolean = false,
//    val userProfileResponse: UserProfileDomainEntity? = null,// Trạng thái loading
    val userProfileResponse: UserProfileDataDomainEntity? = null,
    val error: String? = null,              // Thông báo lỗi
    val successMessage: String? = null,     // Thông báo thành công
    val isLogoutConfirmed: Boolean = false,
    val totalContactRequest: Long = 0,
    val isDefaultDialer: Boolean = false,
)