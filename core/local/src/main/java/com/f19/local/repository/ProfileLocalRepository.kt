package com.f19.local.repository

import com.f19.local.model.ProfileEntity
import kotlinx.coroutines.flow.Flow

interface ProfileLocalRepository {
    fun getAllProfiles(): Flow<List<ProfileEntity>>
    suspend fun getProfileByPhoneNumber(phoneNumber: String): ProfileEntity?
    fun getProfileByPhoneNumberFlow(phoneNumber: String): Flow<ProfileEntity?>
    suspend fun getProfileById(id: String): ProfileEntity?
    suspend fun isPhoneNumberExists(phoneNumber: String): Boolean
    suspend fun getExpiredProfiles(timestamp: Long): List<ProfileEntity>
    suspend fun insertProfile(profile: ProfileEntity)
    suspend fun insertProfiles(profiles: List<ProfileEntity>)
    suspend fun updateProfile(profile: ProfileEntity)
    suspend fun updateTimestamp(phoneNumber: String, timestamp: Long)
    suspend fun updateUserHaveReported(phoneNumber: String, userHaveReported: Boolean?)
    suspend fun deleteProfile(profile: ProfileEntity)
    suspend fun deleteProfileByPhoneNumber(phoneNumber: String)
    suspend fun deleteExpiredProfiles(timestamp: Long)
    suspend fun deleteAllProfiles()
    suspend fun getProfilesCount(): Int
    fun getProfilesUpdatedAfter(timestamp: Long): Flow<List<ProfileEntity>>
}
