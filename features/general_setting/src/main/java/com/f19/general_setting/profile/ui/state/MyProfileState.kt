package com.f19.general_setting.profile.ui.state

import com.f19.general_setting.list_block.ui.view.BlockedNumber


data class RelativeInfo(
    val relation: String = "",
    val name: String = "",
    val phone: String = ""
)

data class WorkInfo(
    val company: String = "",
    val position: String = "",
    val address: String = "",
    val url: String = ""
)

data class SocialMediaInfo(
    val platform: String = "",
    val link: String = ""
)

data class MyProfileState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,

    val avatarUrl: String? = null,
    val name: String = "",
    val phone: String = "",
    val countryCode: String = "+84",
    val birthDate: String = "",
    val hometown: String = "",
    val description: String = "",
    val relatives: List<RelativeInfo> = emptyList(),
    val workInfo: WorkInfo = WorkInfo(),
    val socialMedia: List<SocialMediaInfo> = emptyList(),
    val isAnonymous: Boolean = false,

    val blockedNumbers: List<BlockedNumber> = emptyList(),
    val serialNumbers: List<BlockedNumber> = emptyList(),
    val countryCodes: List<BlockedNumber> = emptyList()
)
