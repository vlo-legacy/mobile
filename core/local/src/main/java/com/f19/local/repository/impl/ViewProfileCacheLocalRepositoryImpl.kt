package com.f19.local.repository.impl

import com.f19.local.dao.ViewProfileCacheDAO
import com.f19.local.model.ViewProfileCacheEntity
import com.f19.local.repository.ViewProfileCacheLocalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ViewProfileCacheLocalRepositoryImpl @Inject constructor(
    private val viewProfileCacheDAO: ViewProfileCacheDAO
) : ViewProfileCacheLocalRepository {
    
    override suspend fun getProfileByPhoneNumber(phoneNumber: String): ViewProfileCacheEntity? {
        return viewProfileCacheDAO.getByPhoneNumber(phoneNumber)
    }
    
    override fun getProfileByPhoneNumberFlow(phoneNumber: String): Flow<ViewProfileCacheEntity?> {
        return viewProfileCacheDAO.getByPhoneNumberFlow(phoneNumber)
    }
    
    override suspend fun isPhoneNumberExists(phoneNumber: String): Boolean {
        return viewProfileCacheDAO.isPhoneNumberExists(phoneNumber)
    }
    
    override suspend fun getExpiredProfiles(timestamp: Long): List<ViewProfileCacheEntity> {
        return viewProfileCacheDAO.getExpiredProfiles(timestamp)
    }
    
    override suspend fun insertProfile(profile: ViewProfileCacheEntity) {
        viewProfileCacheDAO.insert(profile)
    }
    
    override suspend fun insertAllProfiles(profiles: List<ViewProfileCacheEntity>) {
        viewProfileCacheDAO.insertAll(profiles)
    }
    
    override suspend fun updateProfile(profile: ViewProfileCacheEntity) {
        viewProfileCacheDAO.update(profile)
    }
    
    override suspend fun updateTimestamp(phoneNumber: String, timestamp: Long) {
        viewProfileCacheDAO.updateTimestamp(phoneNumber, timestamp)
    }
    
    override suspend fun updateUserHaveReported(phoneNumber: String, userHaveReported: Boolean?) {
        viewProfileCacheDAO.updateUserHaveReported(phoneNumber, userHaveReported)
    }
    
    override suspend fun deleteProfile(profile: ViewProfileCacheEntity) {
        viewProfileCacheDAO.delete(profile)
    }
    
    override suspend fun deleteProfileByPhoneNumber(phoneNumber: String) {
        viewProfileCacheDAO.deleteByPhoneNumber(phoneNumber)
    }
    
    override suspend fun deleteExpiredProfiles(timestamp: Long) {
        viewProfileCacheDAO.deleteExpiredProfiles(timestamp)
    }
    
    override suspend fun deleteAllProfiles() {
        viewProfileCacheDAO.deleteAll()
    }
    
    override suspend fun getProfilesCount(): Int {
        return viewProfileCacheDAO.getCount()
    }
}