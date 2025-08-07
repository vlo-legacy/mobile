package com.f19.chat.setting_password_mesage.event

import androidx.navigation.NavController

sealed class SettingPasswordMessageEvent {
    data class ToggleMessagePassword(val enable: Boolean) : SettingPasswordMessageEvent()
    data class ChangePassword(val navController: NavController) : SettingPasswordMessageEvent()
    data class ToggleFingerprint(val enable: Boolean) : SettingPasswordMessageEvent()
    data class SetError(val error: String) : SettingPasswordMessageEvent()
}