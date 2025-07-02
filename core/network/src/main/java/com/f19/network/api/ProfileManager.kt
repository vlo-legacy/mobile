package com.f19.network.api

import com.f19.model.response.Relationship
import com.f19.model.response.SocialNetwork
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
    val description: String?,
    val address: String?,
    val birthDate: String?,
    val website: String?,
    val email: String?,
    val companyName: String?,
    val avatarUrl: String?,
    val position: String?,
    val companyAddress: String?,
    val companyWebsite: String?,
    val voteCount: Int,
    val lastVotedAt: String?,
    val relationships: List<Relationship>,
    val socialNetworks: List<SocialNetwork>,
    val private: Boolean
)

// Singleton để quản lý thông tin người dùng
object ProfileManager {
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    // Cập nhật thông tin người dùng
    fun updateProfile(newProfile: UserProfile) {
        _userProfile.value = newProfile
    }

    // Lấy thông tin người dùng hiện tại
    fun getProfile(): UserProfile? {
        return _userProfile.value
    }

    // Xóa thông tin người dùng
    fun clearProfile() {
        _userProfile.value = null
    }
}