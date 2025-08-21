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
    
    override suspend fun getProfileById(id: String): ProfileEntity? = 
        profileDao.getProfileById(id)
    
    override suspend fun insertProfile(profile: ProfileEntity) = profileDao.insertProfile(profile)
    
    override suspend fun insertProfiles(profiles: List<ProfileEntity>) = profileDao.insertProfiles(profiles)
    
    override suspend fun updateProfile(profile: ProfileEntity) = profileDao.updateProfile(profile)
    
    override suspend fun deleteProfile(profile: ProfileEntity) = profileDao.deleteProfile(profile)
    
    override suspend fun deleteProfileByPhoneNumber(phoneNumber: String) = 
        profileDao.deleteProfileByPhoneNumber(phoneNumber)
    
    override suspend fun deleteAllProfiles() = profileDao.deleteAllProfiles()
    
    override suspend fun getProfilesCount(): Int = profileDao.getProfilesCount()
    
    override fun getProfilesUpdatedAfter(timestamp: Long): Flow<List<ProfileEntity>> = 
        profileDao.getProfilesUpdatedAfter(timestamp)
}
