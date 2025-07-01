package com.f19.general_setting.profile.ui.state

data class MyProfileState(
    val name: String = "",
    val phone: String = "",
    val birthDate: String = "",
    val hometown: String = "",
    val description: String = "",
    val avatarUrl: String? = null,
    val relatives: List<RelativeInfo> = emptyList(),
    val workInfo: WorkInfo = WorkInfo(),
    val socialMedia: List<SocialMediaInfo> = emptyList(),
    val isAnonymous: Boolean = false,
    val successMessage: String? = null
)

data class RelativeInfo(
    val relation: String,
    val name: String,
    val phone: String
)

data class WorkInfo(
    val company: String = "",
    val position: String = "",
    val address: String = "",
    val url: String = ""
)

data class SocialMediaInfo(
    val platform: String,
    val link: String
)