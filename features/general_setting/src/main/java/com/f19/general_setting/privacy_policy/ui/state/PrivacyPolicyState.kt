package com.f19.general_setting.privacy_policy.ui.state

data class PrivacyPolicyState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val privacyPolicyContent: String = "",
    val selectedLanguage: String = "vi",
) 