package com.f19.chat.setting_password_mesage.event

sealed class SettingPasswordMessageEvent {
    data class ToggleMessagePassword(val enable: Boolean) : SettingPasswordMessageEvent()
    object ChangePassword : SettingPasswordMessageEvent()
    data class ToggleFingerprint(val enable: Boolean) : SettingPasswordMessageEvent()
    data class SetError(val error: String) : SettingPasswordMessageEvent()
}