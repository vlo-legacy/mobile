package com.f19.general_setting.profile.ui.state

import com.f19.model.response.SocialMediaItem
import com.f19.model.response.SocialMediaItemDomainEntity
import com.f19.model.response.UserProfileDataDomainEntity
import com.f19.network.api.ProfileManager
import com.f19.network.api.UserProfile

data class MyProfileState(
    val userProfile: UserProfileDataDomainEntity = UserProfileDataDomainEntity(),
    val socialMediaItems: List<SocialMediaItemDomainEntity> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isLogoutConfirmed: Boolean = false
)