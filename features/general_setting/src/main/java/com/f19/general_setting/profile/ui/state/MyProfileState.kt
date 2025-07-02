package com.f19.general_setting.profile.ui.state

import com.f19.network.api.ProfileManager
import com.f19.network.api.UserProfile

data class MyProfileState(
    val userProfile: UserProfile? = null,
    val successMessage: String? = null,
    val error: String? = null
)