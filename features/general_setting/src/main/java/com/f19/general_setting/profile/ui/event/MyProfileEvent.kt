package com.f19.general_setting.profile.ui.event

import com.f19.model.response.Relationship
import com.f19.model.response.SocialNetwork

sealed class MyProfileEvent {
    data class UpdateName(val name: String) : MyProfileEvent()
    data class UpdatePhone(val phone: String) : MyProfileEvent()
    data class UpdateBirthDate(val birthDate: String) : MyProfileEvent()
    data class UpdateHometown(val hometown: String) : MyProfileEvent()
    data class UpdateDescription(val description: String) : MyProfileEvent()
    data class UpdateAnonymous(val isAnonymous: Boolean) : MyProfileEvent()
    data class AddRelative(val relative: Relationship) : MyProfileEvent()
    data class AddSocialMedia(val social: SocialNetwork) : MyProfileEvent()
    data class RemoveSocialMedia(val socialNetwork: SocialNetwork) : MyProfileEvent()
    data class UpdateWork(
        val companyName: String,
        val position: String,
        val companyAddress: String,
        val companyWebsite: String
    ) : MyProfileEvent()
    object BlockByGroupClicked : MyProfileEvent()
    object UnblockNumberClicked : MyProfileEvent()
    data class UpdateAvatar(val avatarUri: String?) : MyProfileEvent()
    object SaveProfile : MyProfileEvent()
    object DeleteAccount : MyProfileEvent()
}