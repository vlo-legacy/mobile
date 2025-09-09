package com.f19.local.repository.impl

import com.f19.local.dao.ProfileDao
import com.f19.local.model.ProfileEntity
import com.f19.local.repository.ProfileLocalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProfileLocalRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao
) : ProfileLocalRepository {
    
    override fun getAllProfiles(): Flow<List<ProfileEntity>> = profileDao.getAllProfiles()
    
    override suspend fun getProfileByPhoneNumber(phoneNumber: String): ProfileEntity? = 
        profileDao.getProfileByPhoneNumber(phoneNumber)
    
    override fun getProfileByPhoneNumberFlow(phoneNumber: String): Flow<ProfileEntity?> = 
        profileDao.getProfileByPhoneNumberFlow(phoneNumber)
    
    override suspend fun getProfileById(id: String): ProfileEntity? = 
        profileDao.getProfileById(id)
    
    override suspend fun isPhoneNumberExists(phoneNumber: String): Boolean = 
        profileDao.isPhoneNumberExists(phoneNumber)
    
    override suspend fun getExpiredProfiles(timestamp: Long): List<ProfileEntity> = 
        profileDao.getExpiredProfiles(timestamp)
    
    override suspend fun insertProfile(profile: ProfileEntity) = profileDao.insertProfile(profile)
    
    override suspend fun insertProfiles(profiles: List<ProfileEntity>) = profileDao.insertProfiles(profiles)
    
    override suspend fun updateProfile(profile: ProfileEntity) = profileDao.updateProfile(profile)
    
    override suspend fun updateTimestamp(phoneNumber: String, timestamp: Long) = 
        profileDao.updateTimestamp(phoneNumber, timestamp)
    
    override suspend fun updateUserHaveReported(phoneNumber: String, userHaveReported: Boolean?) = 
        profileDao.updateUserHaveReported(phoneNumber, userHaveReported)
    
    override suspend fun deleteProfile(profile: ProfileEntity) = profileDao.deleteProfile(profile)
    
    override suspend fun deleteProfileByPhoneNumber(phoneNumber: String) = 
        profileDao.deleteProfileByPhoneNumber(phoneNumber)
    
    override suspend fun deleteExpiredProfiles(timestamp: Long) = 
        profileDao.deleteExpiredProfiles(timestamp)
    
    override suspend fun deleteAllProfiles() = profileDao.deleteAllProfiles()
    
    override suspend fun getProfilesCount(): Int = profileDao.getProfilesCount()
    
    override fun getProfilesUpdatedAfter(timestamp: Long): Flow<List<ProfileEntity>> = 
        profileDao.getProfilesUpdatedAfter(timestamp)
}
