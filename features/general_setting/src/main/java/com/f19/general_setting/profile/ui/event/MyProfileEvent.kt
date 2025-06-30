
package com.f19.general_setting.profile.ui.event

import com.f19.general_setting.profile.ui.state.RelativeInfo
import com.f19.general_setting.profile.ui.state.SocialMediaInfo
import com.f19.general_setting.profile.ui.state.WorkInfo

sealed class MyProfileEvent {
    object BlockByGroupClicked : MyProfileEvent()
    object UnblockNumberClicked : MyProfileEvent()

    data class UpdateName(val name: String) : MyProfileEvent()
    data class UpdatePhone(val phone: String) : MyProfileEvent()
    data class UpdateBirthDate(val birthDate: String) : MyProfileEvent()
    data class UpdateHometown(val hometown: String) : MyProfileEvent()
    data class UpdateDescription(val description: String) : MyProfileEvent()
    data class UpdateAnonymous(val isAnonymous: Boolean) : MyProfileEvent()
    data class AddRelative(val relative: RelativeInfo) : MyProfileEvent()
    data class AddSocialMedia(val social: SocialMediaInfo) : MyProfileEvent()
    data class UpdateWorkInfo(val workInfo: WorkInfo) : MyProfileEvent()
    data class UpdateAvatar(val avatarUri: String?) : MyProfileEvent()
}
