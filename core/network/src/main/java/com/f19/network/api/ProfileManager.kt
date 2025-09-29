package com.f19.network.api

import com.f19.model.response.Relationship
import com.f19.model.response.RelationshipDomainEntity
import com.f19.model.response.SocialNetwork
import com.f19.model.response.SocialNetworkDomainEntity
import com.f19.model.response.UserProfileDataDomainEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Data class cho mạng xã hội

// Data class cho thông tin người dùng
data class UserProfile(
    val id: String,
    val phoneNumber: String,
    val name: String,
    val userId: String,
    val verified: Boolean,
    val description: String,
    val address: String,
    val birthDate: String,
    val website: String,
    val email: String,
    val companyName: String,
    val avatarUrl: String,
    val position: String,
    val companyAddress: String,
    val companyWebsite: String,
    val voteCount: Int,
    val lastVotedAt: String,
    val relationships: List<RelationshipDomainEntity>,
    val socialNetworks: List<SocialNetworkDomainEntity>,
    val private: Boolean
)

// Singleton để quản lý thông tin người dùng
object ProfileManager {
    private val _userProfile = MutableStateFlow(UserProfileDataDomainEntity())
    val userProfile: StateFlow<UserProfileDataDomainEntity> = _userProfile.asStateFlow()

    // Cập nhật thông tin người dùng
    fun updateProfile(newProfile: UserProfileDataDomainEntity) {
        _userProfile.value = newProfile
    }

    // Lấy thông tin người dùng hiện tại
    fun getProfile(): UserProfileDataDomainEntity {
        return _userProfile.value
    }

    // Xóa thông tin người dùng
    fun clearProfile() {
        _userProfile.value = UserProfileDataDomainEntity()
    }
}