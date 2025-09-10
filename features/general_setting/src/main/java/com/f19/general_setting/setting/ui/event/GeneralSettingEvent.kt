package com.f19.general_setting.setting.ui.event

sealed class GeneralSettingEvent {
    object CallClicked : GeneralSettingEvent()
    object MessageClicked : GeneralSettingEvent()
    object MyProfileClicked : GeneralSettingEvent()
    object InsertClicked : GeneralSettingEvent()
    object ChangeLanguageClicked : GeneralSettingEvent()
    object VolumeClicked : GeneralSettingEvent()
    object NotificationClicked : GeneralSettingEvent()
    object UserGuide : GeneralSettingEvent()
    object ShareClicked : GeneralSettingEvent()
    object SearchRegistrationClicked : GeneralSettingEvent()
    object ManageSTKClicked : GeneralSettingEvent()
    object PrivacyPolicy : GeneralSettingEvent()
    object TermsOfService : GeneralSettingEvent()
    object SupportClicked : GeneralSettingEvent()
    object DeleteAccountClicked : GeneralSettingEvent()
    object LogoutClicked : GeneralSettingEvent()
    object RingtoneClicked : GeneralSettingEvent()
    object DeleteAccountWithUserIdFromRepo : GeneralSettingEvent()
    object ContactRequest : GeneralSettingEvent()
    object RateAppClicked : GeneralSettingEvent()
}