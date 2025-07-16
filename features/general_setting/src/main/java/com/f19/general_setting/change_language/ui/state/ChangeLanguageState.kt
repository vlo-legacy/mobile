package com.f19.general_setting.change_language.ui.state

import com.f19.model.response.SettingBlockResponse

data class ChangeLanguageState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val selectedLanguage: String = "vi", // Default Vietnamese
    val availableLanguages: List<Language> = listOf(
        Language("vi", "Tiếng Việt"),
        Language("en", "English")
    )
)

data class Language(
    val code: String,
    val name: String
)