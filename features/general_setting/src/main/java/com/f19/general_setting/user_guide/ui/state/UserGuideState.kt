package com.f19.general_setting.user_guide.ui.state

data class UserGuideState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val guideContent: String = "",
    val selectedLanguage: String = "vi",
) 