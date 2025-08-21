package com.f19.general_setting.setting.ui.viewmodel

import android.content.Context
import android.content.*
import android.content.Intent
import android.media.RingtoneManager
import android.provider.Settings
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.getRegionAuto
import com.f19.common.constants.Destination
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.search.GetContactRequestUseCase
import com.f19.domain.usecase.user.DeleteAccountUseCase
import com.f19.domain.usecase.user.GetProfileUseCase
import com.f19.domain.usecase.user.UpdateBlockSettingUseCase
import com.f19.general_setting.setting.ui.event.GeneralSettingEvent
import com.f19.general_setting.setting.ui.state.GeneralSettingState
import com.f19.local.key.AppKey
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.response.DeleteAccountParam
import com.f19.model.response.DeleteTokenResponse
import com.f19.model.response.Relationship
import com.f19.model.response.SocialNetwork
import com.f19.model.response.UserProfileData
import com.f19.model.response.UserProfileResponse
import com.f19.network.api.ProfileManager
import com.f19.network.api.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GeneralSettingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userSettingRepository: UserSettingLocalRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val getContactRequestUseCase:GetContactRequestUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(GeneralSettingState())
    val state = _state.asStateFlow()

    init {
        getProfile()
        getContactRequest()
        viewModelScope.launch {
            ProfileManager.userProfile.collectLatest { userProfile ->
                val userProfileData = mapUserProfileToUserProfileData(userProfile)
                _state.update {
                    it.copy(
                        userProfileResponse = it.userProfileResponse?.copy(data = userProfileData)
                            ?: UserProfileResponse(
                                code = 200,
                                message = "Success",
                                success = true,
                                data = userProfileData
                            )
                    )
                }
            }
        }
    }

    private fun getContactRequest(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            getContactRequestUseCase.execute(page = 0, size = 10)
                .onSuccess { response ->
                    _state.update { 
                        it.copy(
                            contactRequestResponse = response.data,
                            isLoading = false,
                            successMessage = "Lấy danh sách yêu cầu liên lạc thành công"
                        ) 
                    }
                }
                .onFailure { exception ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Có lỗi xảy ra khi lấy danh sách yêu cầu liên lạc"
                        ) 
                    }
                }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(error = null, successMessage = null) }
    }

    private fun mapUserProfileToUserProfileData(userProfile: UserProfile?): UserProfileData? {
        if (userProfile == null) return null
        return UserProfileData(
            id = userProfile.id,
            phoneNumber = userProfile.phoneNumber,
            name = userProfile.name,
            userId = userProfile.userId,
            verified = userProfile.verified,
            description = userProfile.description,
            address = userProfile.address,
            birthDate = userProfile.birthDate,
            website = userProfile.website,
            email = userProfile.email,
            companyName = userProfile.companyName,
            avatarUrl = userProfile.avatarUrl,
            position = userProfile.position,
            companyAddress = userProfile.companyAddress,
            companyWebsite = userProfile.companyWebsite,
            voteCount = userProfile.voteCount,
            lastVotedAt = userProfile.lastVotedAt,
            relationships = userProfile.relationships,
            socialNetworks = userProfile.socialNetworks,
            privateView = userProfile.private
        )
    }

    fun onEvent(event: GeneralSettingEvent, navController: androidx.navigation.NavController? = null) {
        when (event) {
            is GeneralSettingEvent.ContactRequest->{
                navController?.navigate(Destination.ContactRequestDetail.path)
            }
            is GeneralSettingEvent.CallClicked -> {
                navController?.navigate(Destination.BlockManage.path)
            }
            is GeneralSettingEvent.MyProfileClicked -> {
                navController?.navigate(Destination.MyProfile.path)
            }
            is GeneralSettingEvent.MessageClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Tin nhắn") }
            }
            is GeneralSettingEvent.InsertClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến cài đặt Chèn") }
            }
            is GeneralSettingEvent.ChangeLanguageClicked -> {
                navController?.navigate(Destination.ChangeLanguage.path)
            }
            is GeneralSettingEvent.RingtoneClicked -> {
                navController?.let { controller ->
                    val ringtoneIntent = Intent(Settings.ACTION_SOUND_SETTINGS).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
                    }
                    try {
                        controller.context.startActivity(ringtoneIntent)
                    } catch (e: Exception) {
                        Log.e("RingtoneError", "Error opening ringtone settings: ${e.message}")
                        _state.update { it.copy(error = "Không thể mở cài đặt nhạc chuông: ${e.message}") }
                    }
                } ?: run {
                    _state.update { it.copy(error = "Không thể mở cài đặt nhạc chuông: navController null") }
                }
            }
            is GeneralSettingEvent.VolumeClicked -> {
                navController?.let { controller ->
                    val volumeIntent = Intent(Settings.ACTION_SOUND_SETTINGS)
                    try {
                        controller.context.startActivity(volumeIntent)
                    } catch (e: Exception) {
                        Log.e("VolumeError", "Error opening sound settings: ${e.message}")
                        _state.update { it.copy(error = "Không thể mở cài đặt âm lượng: ${e.message}") }
                    }
                } ?: run {
                    _state.update { it.copy(error = "Không thể mở cài đặt âm lượng: navController null") }
                }
            }
            is GeneralSettingEvent.NotificationClicked -> {
                navController?.navigate(Destination.SettingNotification.path)
            }
            is GeneralSettingEvent.UserGuide -> {
                navController?.navigate(Destination.UserGuide.path)
            }
            is GeneralSettingEvent.ShareClicked -> {
                navController?.let { controller ->
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "Hãy thử ứng dụng tuyệt vời này: https://play.google.com/store/apps/details?id=com.longavtl.vocabulary")
                        type = "text/plain"
                    }
                    val chooser = Intent.createChooser(shareIntent, "Chia sẻ ứng dụng qua")
                    controller.context.startActivity(chooser)
                } ?: run {
                    _state.update { it.copy(error = "Không thể chia sẻ: navController null") }
                }
            }
            is GeneralSettingEvent.SearchRegistrationClicked -> {
                navController?.navigate(Destination.ViewedMe.path)
            }

            is GeneralSettingEvent.ManageSTKClicked -> {
                navController?.navigate(Destination.BlackList.path)
            }
            is GeneralSettingEvent.PrivacyPolicy -> {
                navController?.navigate(Destination.PrivacyPolicy.path)
            }
            is GeneralSettingEvent.TermsOfService -> {
                navController?.navigate(Destination.TermsOfService.path)
            }
            is GeneralSettingEvent.DeleteAccountClicked -> {
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    try {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Tài khoản đã được xóa",
                                isLogoutConfirmed = true
                            )
                        }
                    } catch (e: Exception) {
                        _state.update {
                            it.copy(isLoading = false, error = "Lỗi xóa tài khoản: ${e.message}")
                        }
                    }
                }
            }
            is GeneralSettingEvent.LogoutClicked -> {
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    try {
                        userSettingRepository.clearSessionToken()
                        val prefs = context.getSharedPreferences(AppKey.Key, Context.MODE_PRIVATE)
                        prefs.edit { putBoolean(AppKey.NOTIFICATION_FCM, false) }
                        _state.update {
                            it.copy(
                                isLoading = false,
                                successMessage = "Đăng xuất thành công",
                                isLogoutConfirmed = true
                            )
                        }
                        navController?.navigate("auth_route") {
                            popUpTo("home_route") { inclusive = true }
                            launchSingleTop = true
                        }
                    } catch (e: Exception) {
                        _state.update {
                            it.copy(isLoading = false, error = "Lỗi đăng xuất: ${e.message}")
                        }
                    }
                }
            }
            is GeneralSettingEvent.DeleteAccountWithUserIdFromRepo -> {
                _state.update { it.copy(isLoading = true) }
                viewModelScope.launch {
                    try {
                        // Đọc userId từ userSettingRepository
                        val userSetting = userSettingRepository.getUserSetting().firstOrNull()
                        val userId = userSetting?.userId

                        if (userId.isNullOrEmpty()) {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = "Không tìm thấy thông tin người dùng"
                                )
                            }
                            return@launch
                        }

                        Log.d("GeneralSettingViewModel", "Deleting account for userId: $userId")

                        // Call API delete account với userId từ repository
                        deleteAccountUseCase.execute(DeleteAccountParam(userId)).onSuccess { response ->
                            if (response.code == 200) {
                                // Xóa thành công -> clear local data và logout
                                userSettingRepository.clearUserSetting()
                                ProfileManager.clearProfile()

                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        successMessage = "Tài khoản đã được xóa thành công",
                                        isLogoutConfirmed = true
                                    )
                                }
                                Log.e("GeneralSettingViewModel", "Delete account error: code 200")
                                // Điều hướng về màn hình auth
                                navController?.navigate("auth_route") {
                                    popUpTo("home_route") { inclusive = true }
                                    launchSingleTop = true
                                }
                            } else {
                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        error = "Lỗi xóa tài khoản (Code: ${response.code})"
                                    )
                                }
                            }
                        }.onFailure { error ->
                            Log.e("GeneralSettingViewModel", "Delete account error: $error")
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = "Lỗi xóa tài khoản: ${error.message}"
                                )
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("GeneralSettingViewModel", "Delete account exception: $e")
                        _state.update {
                            it.copy(isLoading = false, error = "Lỗi xóa tài khoản: ${e.message}")
                        }
                    }
                }
            }

            is GeneralSettingEvent.SupportClicked -> {
                navController?.let { controller ->
                    val phoneNumber = "0386113225"
                    val callIntent = Intent(Intent.ACTION_CALL).apply {
                        data = android.net.Uri.parse("tel:$phoneNumber")
                    }
                    try {
                        controller.context.startActivity(callIntent)
                        Log.d("SupportCall", "Initiating call to: $phoneNumber")
                    } catch (e: Exception) {
                        Log.e("SupportCallError", "Error initiating call: ${e.message}")
                        _state.update { it.copy(error = "Không thể thực hiện cuộc gọi. Vui lòng thử lại!") }
                    }
                } ?: run {
                    _state.update { it.copy(error = "Không thể thực hiện cuộc gọi: navController null") }
                }
            }
        }
    }

    private fun getProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getProfileUseCase.execute().onSuccess { response ->
                Log.d("GeneralSettingViewModel", "API Response: $response")
                if (response.success) {
                    val country=context.getRegionAuto(response.data?.phoneNumber.toString())
                    context.baseConfig.userCountryVlo=country
                    response.data?.let { data ->
                        val userProfile = UserProfile(
                            id = data.id ?: "",
                            phoneNumber = data.phoneNumber ?: "",
                            name = data.name ?: "",
                            userId = data.userId ?: "",
                            verified = data.verified ?: false,
                            description = data.description,
                            address = data.address,
                            birthDate = data.birthDate,
                            website = data.website,
                            email = data.email,
                            companyName = data.companyName,
                            avatarUrl = data.avatarUrl,
                            position = data.position,
                            companyAddress = data.companyAddress,
                            companyWebsite = data.companyWebsite,
                            voteCount = data.voteCount ?: 0,
                            lastVotedAt = data.lastVotedAt,
                            relationships = data.relationships?.map { rel ->
                                Relationship(
                                    id = rel.id ?: "",
                                    name = rel.name ?: "",
                                    phone = rel.phone ?: "",
                                    familyRelationshipCode = rel.familyRelationshipCode ?: "",
                                    familyRelationshipName = rel.familyRelationshipName ?: ""
                                )
                            } ?: emptyList(),
                            socialNetworks = data.socialNetworks?.map { net ->
                                SocialNetwork(
                                    id = net.id ?: "",
                                    link = net.link ?: "",
                                    socialMediaLinkCode = net.socialMediaLinkCode ?: "",
                                    socialMediaLinkName = net.socialMediaLinkName ?: ""
                                )
                            } ?: emptyList(),
                            private = data.privateView ?: false
                        )
                        ProfileManager.updateProfile(userProfile)
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            userProfileResponse = response,
                            successMessage = "Tải hồ sơ thành công"
                        )
                    }
                    Log.d("GeneralSettingViewModel", "Updated state: ${state.value.userProfileResponse?.data}")
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = ErrorMessages.UNKNOWN_ERROR
                        )
                    }
                }
            }.onFailure { err ->
                Log.e("GeneralSettingViewModel", "API Error: $err")
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = err.message ?: ErrorMessages.UNKNOWN_ERROR
                    )
                }
            }
        }
    }
}