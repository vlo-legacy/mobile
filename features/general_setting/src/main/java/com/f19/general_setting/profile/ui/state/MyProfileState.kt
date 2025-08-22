package com.f19.general_setting.profile.ui.state

import com.f19.model.response.SocialMediaItem
import com.f19.network.api.ProfileManager
import com.f19.network.api.UserProfile

data class MyProfileState(
    val userProfile: UserProfile? = null,
    val socialMediaItems: List<SocialMediaItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isLogoutConfirmed: Boolean = false
)