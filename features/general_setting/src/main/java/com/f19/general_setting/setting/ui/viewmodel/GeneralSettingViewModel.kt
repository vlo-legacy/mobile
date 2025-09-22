package com.f19.general_setting.setting.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.call.extensions.getRegionAuto
import com.f19.call.extensions.isDefaultDialer
import com.f19.call.extensions.userSettingVlo
import com.f19.common.constants.Destination
import com.f19.designsystem.constants.AppConstants
//import com.f19.common.utils.AppConstant
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.search.impl.GetContactRequestUseCase
import com.f19.domain.usecase.user.impl.DeleteAccountUseCase
import com.f19.domain.usecase.user.impl.GetProfileUseCase
import com.f19.general_setting.setting.ui.event.GeneralSettingEvent
import com.f19.general_setting.setting.ui.state.GeneralSettingState
import com.f19.local.key.AppKey
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.DeleteAccountParam
import com.f19.model.response.Relationship
import com.f19.model.response.SocialNetwork
import com.f19.model.response.UserProfileDataDomainEntity
import com.f19.model.response.UserProfileDomainEntity
import com.f19.network.api.ProfileManager
import com.f19.network.api.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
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
    private val getContactRequestUseCase: GetContactRequestUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(GeneralSettingState())
    val state = _state.asStateFlow()

    init {
        checkIsDefaultDialer()
        getProfile()
        getContactRequest()
        viewModelScope.launch {
            ProfileManager.userProfile.collectLatest {
                _state.update {
                    it.copy(
                        userProfileResponse = it.userProfileResponse
                    )
                }
            }
        }
    }

    fun checkIsDefaultDialer(){
        viewModelScope.launch {
            delay(5000)
            _state.update { it.copy(isDefaultDialer = context.isDefaultDialer()) }
        }
    }

    private fun getContactRequest() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getContactRequestUseCase(page = 0, size = 10)
                .onSuccess { response ->
                    _state.update {
                        it.copy(
                            totalContactRequest = response.total,
                            isLoading = false,
                            successMessage = "Lấy danh sách yêu cầu liên lạc thành công"
                        )
                    }
                }
                .onError { exception ->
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

    private fun mapUserProfileToUserProfileData(userProfile: UserProfile?): UserProfileDataDomainEntity? {
        if (userProfile == null) return null
        return UserProfileDataDomainEntity(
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
            is GeneralSettingEvent.ContactRequest -> {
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
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Hãy thử ứng dụng tuyệt vời này: https://play.google.com/apps/internaltest/4701124257506423472"
                        )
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
                logout()
                navController?.navigate("auth_route") {
                    popUpTo("home_route") { inclusive = true }
                    launchSingleTop = true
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

                                userSettingRepository.clearUserSetting()
                                ProfileManager.clearProfile()

                                _state.update {
                                    it.copy(
                                        isLoading = false,
                                        successMessage = "Tài khoản đã được xóa thành công",
                                        isLogoutConfirmed = true
                                    )
                                }

                        }.onError { error ->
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
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = "mailto:${AppConstants.SUPPORT_EMAIL}".toUri()
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // Thêm cờ này
                }
                context.startActivity(intent)
            }

            is GeneralSettingEvent.RateAppClicked -> {
                try {
                    // Thử mở Google Play Store trực tiếp
                    val playStoreIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("market://details?id=${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }

                    // Kiểm tra xem có ứng dụng nào có thể xử lý intent này không
                    if (playStoreIntent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(playStoreIntent)
                    } else {
                        // Nếu không có Google Play Store, mở trình duyệt web
                        val webIntent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(webIntent)
                    }
                } catch (e: Exception) {
                    Log.e("RateAppError", "Error opening app store: ${e.message}")
                    _state.update { it.copy(error = "Không thể mở cửa hàng ứng dụng: ${e.message}") }
                }
            }
        }
    }

    private fun logout(){
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                userSettingRepository.clearSessionToken()
                clearCache()
                _state.update {
                    it.copy(
                        isLoading = false,
                        successMessage = "Đăng xuất thành công",
                        isLogoutConfirmed = true
                    )
                }

            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = "Lỗi đăng xuất: ${e.message}")
                }
            }
        }
    }

    private suspend fun clearCache(){
        context.blockBySerialDB.deleteAll()
        context.blockByCountryDB.deleteAll()
        context.contactVloBlockDB.deleteAll()
        context.baseConfig.isBlockForeignNumbersVlo=false
        context.baseConfig.isBlockUnknownNumbersVlo=false
        context.baseConfig.blockStatusVlo=null
        val prefs = context.getSharedPreferences(AppKey.Key, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(AppKey.NOTIFICATION_FCM, false) }
    }

    private fun getProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getProfileUseCase.execute().onSuccess { response ->
                    val country = context.getRegionAuto(response.data?.phoneNumber.toString())
                    context.baseConfig.userCountryVlo = country
                    response.data?.let { data ->
                        ProfileManager.updateProfile(data)
                    }
                    _state.update {
                        it.copy(
                            isLoading = false,
                            userProfileResponse = response.data,
                            successMessage = "Tải hồ sơ thành công"
                        )
                    }
            }.onError { err ->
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