package com.f19.local.repository

import com.f19.local.model.ViewProfileCacheEntity
import kotlinx.coroutines.flow.Flow

interface ViewProfileCacheLocalRepository {
    
    suspend fun getProfileByPhoneNumber(phoneNumber: String): ViewProfileCacheEntity?
    
    fun getProfileByPhoneNumberFlow(phoneNumber: String): Flow<ViewProfileCacheEntity?>
    
    suspend fun isPhoneNumberExists(phoneNumber: String): Boolean
    
    suspend fun getExpiredProfiles(timestamp: Long): List<ViewProfileCacheEntity>
    
    suspend fun insertProfile(profile: ViewProfileCacheEntity)
    
    suspend fun insertAllProfiles(profiles: List<ViewProfileCacheEntity>)
    
    suspend fun updateProfile(profile: ViewProfileCacheEntity)
    
    suspend fun updateTimestamp(phoneNumber: String, timestamp: Long)
    
    suspend fun updateUserHaveReported(phoneNumber: String, userHaveReported: Boolean?)
    
    suspend fun deleteProfile(profile: ViewProfileCacheEntity)
    
    suspend fun deleteProfileByPhoneNumber(phoneNumber: String)
    
    suspend fun deleteExpiredProfiles(timestamp: Long)
    
    suspend fun deleteAllProfiles()
    
    suspend fun getProfilesCount(): Int
}
