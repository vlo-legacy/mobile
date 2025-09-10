package com.f19.general_setting.terms_of_service.ui.state

data class TermsOfServiceState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val termsContent: String = "",
    val selectedLanguage: String = "vi",
) 