package com.f19.general_setting.change_language.ui.event

sealed class ChangeLanguageEvent {
    data class SelectLanguage(val languageCode: String) : ChangeLanguageEvent()
    object SaveLanguage : ChangeLanguageEvent()
    object ClearMessage : ChangeLanguageEvent()
}