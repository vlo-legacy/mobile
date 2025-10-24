package com.f19.general_setting.profile.ui.viewmodel

import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.call.extensions.baseConfig
import com.f19.call.extensions.blockByCountryDB
import com.f19.call.extensions.blockBySerialDB
import com.f19.call.extensions.contactVloBlockDB
import com.f19.call.extensions.favouriteLocalDB
import com.f19.call.extensions.profileDB
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.impl.GetSocialMediaUseCase
import com.f19.domain.usecase.user.impl.UpdateAvatarUseCase
import com.f19.domain.usecase.user.impl.UpdatePrivateModeUseCase
import com.f19.domain.usecase.user.impl.UpdateProfileUseCase
import com.f19.domain.usecase.user.impl.DeleteAccountUseCase
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.general_setting.profile.ui.state.MyProfileState
import com.f19.local.key.AppKey
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.request.RelationshipRequest
import com.f19.model.request.SocialNetworkRequest
import com.f19.model.response.DeleteAccountParam
import com.f19.network.api.ProfileManager
import com.f19.network.api.UserProfile
import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import com.f19.model.response.UserProfileDataDomainEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val getSocialMediaUseCase: GetSocialMediaUseCase,
    private val updateAvatarUseCase: UpdateAvatarUseCase,
    private val updatePrivateModeUseCase: UpdatePrivateModeUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val userSettingRepository: UserSettingLocalRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val _state = MutableStateFlow(MyProfileState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            ProfileManager.userProfile.collectLatest { userProfile ->
                _state.update { it.copy(userProfile = userProfile) }
            }
        }
        fetchSocialMedia()
    }

    private fun fetchSocialMedia() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getSocialMediaUseCase.execute().onSuccess { response ->
                if (response.success) {
                    response.data.content?.let { socialMediaItems ->
                        _state.update {
                            it.copy(
                                socialMediaItems = socialMediaItems,
                                isLoading = false
                            )
                        }
                    }
                } else {
                    _state.update {
                        it.copy(
                            error = ErrorMessages.UNKNOWN_ERROR,
                            isLoading = false
                        )
                    }
                }
            }.onError { err ->
                _state.update {
                    it.copy(
                        error = err.message ?: ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun updateAvatar(file: File) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val currentProfile = state.value.userProfile
            if (currentProfile == null) {
                _state.update {
                    it.copy(
                        error = ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false
                    )
                }
                return@launch
            }

            updateAvatarUseCase.execute(
                imageFile = file,
                name = currentProfile.name,
                phoneNumber = currentProfile.phoneNumber
            ).onSuccess { response ->
                response.data.let { avatarUrl ->
                    updateProfile { it.copy(avatarUrl = avatarUrl) }
                    _state.update {
                        it.copy(
                            successMessage = context.getString(com.f19.l10n.R.string.mp_message_upload_image_success),
                            isLoading = false
                        )
                    }
                }

            }.onError { err ->
                _state.update {
                    it.copy(
                        error = err.message ?: ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onEvent(event: MyProfileEvent) {
        when (event) {
            is MyProfileEvent.UpdateName -> {
                updateProfile { it.copy(name = event.name) }
            }

            is MyProfileEvent.UpdatePhone -> {
                updateProfile { it.copy(phoneNumber = event.phone) }
            }

            is MyProfileEvent.UpdateBirthDate -> {
                updateProfile { it.copy(birthDate = event.birthDate) }
            }

            is MyProfileEvent.UpdateHometown -> {
                updateProfile { it.copy(address = event.hometown) }
            }

            is MyProfileEvent.UpdateDescription -> {
                updateProfile { it.copy(description = event.description) }
            }

            is MyProfileEvent.UpdateAnonymous -> {
                val currentPrivateMode = state.value.userProfile?.privateView ?: false
                val newPrivateMode = !currentPrivateMode
                updatePrivateMode(newPrivateMode)
            }

            is MyProfileEvent.AddRelative -> {
                updateProfile {
                    it.copy(relationships = it.relationships + event.relative)
                }
            }

            is MyProfileEvent.RemoveSocialMedia -> {
                updateProfile {
                    it.copy(socialNetworks = it.socialNetworks.filter { net -> net.id != event.socialNetwork.id })
                }
            }

            is MyProfileEvent.AddSocialMedia -> {
                updateProfile {
                    it.copy(socialNetworks = it.socialNetworks + event.social)
                }
            }

            is MyProfileEvent.UpdateWork -> {
                updateProfile {
                    it.copy(
                        companyName = event.companyName,
                        position = event.position,
                        companyAddress = event.companyAddress,
                        companyWebsite = event.companyWebsite
                    )
                }
            }

            is MyProfileEvent.UpdateAvatar -> {
                event.avatarUri?.let { uri ->
                    val file = File(uri)
                    updateAvatar(file)
                }
            }

            is MyProfileEvent.SaveProfile -> {
                saveProfile()
            }

            is MyProfileEvent.DeleteAccount -> {
                deleteAccount()
            }
        }
    }

    private fun updatePrivateMode(isPrivate: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            updatePrivateModeUseCase.execute(isPrivate).onSuccess { response ->
                updateProfile { it.copy(privateView = isPrivate) }
                _state.update {
                    it.copy(
                        successMessage = if (isPrivate) context.getString(com.f19.l10n.R.string.mp_incognito_mode_success) else context.getString(
                            com.f19.l10n.R.string.mp_incognito_mode_disabled
                        ),
                        isLoading = false
                    )
                }

            }.onError { err ->
                _state.update {
                    it.copy(
                        error = err.message ?: ErrorMessages.UNKNOWN_ERROR,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun logout(){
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
    private fun updateProfile(transform: (UserProfileDataDomainEntity) -> UserProfileDataDomainEntity) {
        val currentProfile = state.value.userProfile
        val newProfile = transform(currentProfile)
        ProfileManager.updateProfile(newProfile)
        _state.update { it.copy(userProfile = newProfile) }
    }

    private fun saveProfile() {
        val profile = state.value.userProfile ?: return
        val formattedBirthDate = profile.birthDate.let { birthDate ->
            try {
                val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val date = inputFormat.parse(birthDate)
                date?.let { outputFormat.format(it) } ?: birthDate
            } catch (e: Exception) {
                birthDate
            }
        }

        val request = UpdateProfileRequest(
            name = profile.name,
            phoneNumber = profile.phoneNumber,
            description = profile.description,
            address = profile.address,
            birthDate = formattedBirthDate,
            website = profile.website,
            email = profile.email,
            companyName = profile.companyName,
            position = profile.position,
            companyAddress = profile.companyAddress,
            companyWebsite = profile.companyWebsite,
            socialNetworks = profile.socialNetworks.map { net ->
                SocialNetworkRequest(
                    code = net.code,
                    name = net.name,
                    iconURL = net.iconURL,
                    link = net.link
                )
            }
        )
        viewModelScope.launch {
            _state.update { it.copy(error = null, successMessage = null) }
            updateProfileUseCase.execute(request).onSuccess { response ->
                if (response.success) {
                    _state.update { it.copy(successMessage = context.getString(com.f19.l10n.R.string.mp_message_save_profile_success)) }
                } else {
                    _state.update { it.copy(error = ErrorMessages.UNKNOWN_ERROR) }
                }
            }.onError { err ->
                _state.update { it.copy(error = err.message ?: ErrorMessages.UNKNOWN_ERROR) }
            }
        }
    }

    private fun deleteAccount() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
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


                deleteAccountUseCase.execute(DeleteAccountParam(userId)).onSuccess { response ->
                    userSettingRepository.clearUserSetting()
                    clearCache()

                    _state.update {
                        it.copy(
                            isLoading = false,
                            successMessage = context.getString(com.f19.l10n.R.string.dbl_message_success),
                            isLogoutConfirmed = true
                        )
                    }
                }.onError { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Lỗi xóa tài khoản: ${error.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = "Lỗi xóa tài khoản: ${e.message}")
                }
            }
        }
    }

    private suspend fun clearCache() {
        context.blockBySerialDB.deleteAll()
        context.blockByCountryDB.deleteAll()
        context.contactVloBlockDB.deleteAll()
        context.favouriteLocalDB.deleteAllFavoriteContacts()
        context.profileDB.deleteProfileByPhoneNumber(_state.value.userProfile.phoneNumber)
        context.baseConfig.isBlockForeignNumbersVlo = false
        context.baseConfig.isBlockUnknownNumbersVlo = false
        context.baseConfig.blockStatusVlo = null
        val prefs = context.getSharedPreferences(AppKey.Key, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(AppKey.NOTIFICATION_FCM, false) }
    }
}