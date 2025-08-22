package com.f19.general_setting.profile.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.f19.domain.di.ErrorMessages
import com.f19.domain.usecase.user.GetSocialMediaUseCase
import com.f19.domain.usecase.user.UpdateAvatarUseCase
import com.f19.domain.usecase.user.UpdatePrivateModeUseCase
import com.f19.domain.usecase.user.UpdateProfileUseCase
import com.f19.domain.usecase.user.DeleteAccountUseCase
import com.f19.general_setting.profile.ui.event.MyProfileEvent
import com.f19.general_setting.profile.ui.state.MyProfileState
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.request.RelationshipRequest
import com.f19.model.request.SocialNetworkRequest
import com.f19.model.response.DeleteAccountParam
import com.f19.network.api.ProfileManager
import com.f19.network.api.UserProfile
import com.f19.local.repository.UserSettingLocalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MyProfileViewModel @Inject constructor(
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val getSocialMediaUseCase: GetSocialMediaUseCase,
    private val updateAvatarUseCase: UpdateAvatarUseCase,
    private val updatePrivateModeUseCase: UpdatePrivateModeUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val userSettingRepository: UserSettingLocalRepository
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
                    response.data?.content?.let { socialMediaItems ->
                        _state.update { it.copy(socialMediaItems = socialMediaItems, isLoading = false) }
                        Log.d("MyProfileViewModel", "Social media fetched: $socialMediaItems")
                    }
                } else {
                    _state.update { it.copy(error = ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                    Log.e("MyProfileViewModel", "Failed to fetch social media: ${response.message}")
                }
            }.onFailure { err ->
                _state.update { it.copy(error = err.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                Log.e("MyProfileViewModel", "Error fetching social media: $err")
            }
        }
    }

    private fun updateAvatar(file: File) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            updateAvatarUseCase.execute(file).onSuccess { response ->
                if (response.success) {
                    response.data?.let { avatarUrl ->
                        updateProfile { it.copy(avatarUrl = avatarUrl) }
                        _state.update { it.copy(successMessage = "Tải ảnh đại diện thành công", isLoading = false) }
                        Log.d("MyProfileViewModel", "Avatar updated successfully: $avatarUrl")
                    }
                } else {
                    _state.update { it.copy(error = response.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                    Log.e("MyProfileViewModel", "Failed to update avatar: ${response.message}")
                }
            }.onFailure { err ->
                _state.update { it.copy(error = err.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                Log.e("MyProfileViewModel", "Error updating avatar: $err")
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
                val currentPrivateMode = state.value.userProfile?.private ?: false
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
                Log.d("MyProfileViewModel", "Removed social media: ${event.socialNetwork.socialMediaLinkName}")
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
            is MyProfileEvent.BlockByGroupClicked -> {
                _state.update { it.copy(successMessage = "Chuyển đến chặn theo nhóm số") }
            }
            is MyProfileEvent.UnblockNumberClicked -> {
                _state.update { it.copy(successMessage = "Số đã được bỏ chặn") }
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
                if (response.success) {
                    updateProfile { it.copy(private = isPrivate) }
                    _state.update {
                        it.copy(
                            successMessage = if (isPrivate) "Đã bật chế độ ẩn danh" else "Đã tắt chế độ ẩn danh",
                            isLoading = false
                        )
                    }
                    Log.d("MyProfileViewModel", "Private mode updated successfully: $isPrivate")
                } else {
                    _state.update { it.copy(error = response.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                    Log.e("MyProfileViewModel", "Failed to update private mode: ${response.message}")
                }
            }.onFailure { err ->
                _state.update { it.copy(error = err.message ?: ErrorMessages.UNKNOWN_ERROR, isLoading = false) }
                Log.e("MyProfileViewModel", "Error updating private mode: $err")
            }
        }
    }
    private fun updateProfile(transform: (UserProfile) -> UserProfile) {
        val currentProfile = state.value.userProfile
        if (currentProfile != null) {
            val newProfile = transform(currentProfile)
            ProfileManager.updateProfile(newProfile)
            _state.update { it.copy(userProfile = newProfile) }
        } else {
            Log.w("MyProfileViewModel", "Cannot update profile: currentProfile is null")
            _state.update { it.copy(error = "Không thể cập nhật: Hồ sơ trống") }
        }
    }

    private fun saveProfile() {
        val profile = state.value.userProfile ?: return
        val formattedBirthDate = profile.birthDate?.let { birthDate ->
            try {
                val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val date = inputFormat.parse(birthDate)
                date?.let { outputFormat.format(it) } ?: birthDate
            } catch (e: Exception) {
                Log.e("MyProfileViewModel", "Error parsing birthDate: ${e.message}")
                birthDate
            }
        }

        val request = UpdateProfileRequest(
            name = profile.name,
            description = profile.description,
            address = profile.address,
            birthDate = formattedBirthDate,
            website = profile.website,
            email = profile.email,
            companyName = profile.companyName,
            position = profile.position,
            companyAddress = profile.companyAddress,
            companyWebsite = profile.companyWebsite,
            relationships = profile.relationships.map { rel ->
                RelationshipRequest(
                    name = rel.name,
                    phone = rel.phone,
                    familyRelationshipCode = rel.familyRelationshipCode
                )
            },
            socialNetworks = profile.socialNetworks.map { net ->
                SocialNetworkRequest(
                    link = net.link,
                    socialMediaLinkCode = net.socialMediaLinkCode
                )
            }
        )
        viewModelScope.launch {
            _state.update { it.copy(error = null, successMessage = null) }
            updateProfileUseCase.execute(request).onSuccess { response ->
                if (response.success) {
                    _state.update { it.copy(successMessage = "Lưu hồ sơ thành công") }
                    Log.d("MyProfileViewModel", "Profile saved successfully: $response")
                } else {
                    _state.update { it.copy(error = ErrorMessages.UNKNOWN_ERROR) }
                    Log.e("MyProfileViewModel", "Failed to save profile: ${response.message}")
                }
            }.onFailure { err ->
                _state.update { it.copy(error = err.message ?: ErrorMessages.UNKNOWN_ERROR) }
                Log.e("MyProfileViewModel", "Error saving profile: $err")
            }
        }
    }

    private fun deleteAccount() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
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

                Log.d("MyProfileViewModel", "Deleting account for userId: $userId")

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
                        Log.d("MyProfileViewModel", "Delete account successful: code 200")
                    } else {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Lỗi xóa tài khoản (Code: ${response.code})"
                            )
                        }
                    }
                }.onFailure { error ->
                    Log.e("MyProfileViewModel", "Delete account error: $error")
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Lỗi xóa tài khoản: ${error.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("MyProfileViewModel", "Delete account exception: $e")
                _state.update {
                    it.copy(isLoading = false, error = "Lỗi xóa tài khoản: ${e.message}")
                }
            }
        }
    }
}