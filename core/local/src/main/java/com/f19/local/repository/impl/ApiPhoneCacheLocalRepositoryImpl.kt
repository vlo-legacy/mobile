package com.f19.local.repository.impl

import com.f19.local.dao.ApiPhoneCacheDAO
import com.f19.local.model.ApiPhoneCacheEntity
import com.f19.local.repository.ApiPhoneCacheLocalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ApiPhoneCacheLocalRepositoryImpl @Inject constructor(
    private val apiPhoneCacheDAO: ApiPhoneCacheDAO
) : ApiPhoneCacheLocalRepository {

    override fun getAllPhoneCache(): Flow<List<ApiPhoneCacheEntity>?> = 
        apiPhoneCacheDAO.getAll()

    override suspend fun getPhoneCacheByNumber(phoneNumber: String): ApiPhoneCacheEntity? = 
        apiPhoneCacheDAO.getByPhone(phoneNumber)

    override suspend fun isPhoneCached(phoneNumber: String): Boolean = 
        apiPhoneCacheDAO.isPhoneCached(phoneNumber)

    override suspend fun getPhoneCacheByClassification(classification: String): List<ApiPhoneCacheEntity> = 
        apiPhoneCacheDAO.getByClassification(classification)

    override suspend fun getPhoneCacheByUserId(userId: String): List<ApiPhoneCacheEntity> = 
        apiPhoneCacheDAO.getByUserId(userId)

    override suspend fun insertPhoneCache(phoneCache: ApiPhoneCacheEntity) = 
        apiPhoneCacheDAO.insert(phoneCache)

    override suspend fun insertAllPhoneCache(phoneCaches: List<ApiPhoneCacheEntity>) = 
        apiPhoneCacheDAO.insertAll(phoneCaches)

    override suspend fun updatePhoneCache(phoneCache: ApiPhoneCacheEntity) = 
        apiPhoneCacheDAO.update(phoneCache)

    override suspend fun updateTimestamp(phoneNumber: String, updatedAt: Long) = 
        apiPhoneCacheDAO.updateTimestamp(phoneNumber, updatedAt)

    override suspend fun deletePhoneCache(phoneCache: ApiPhoneCacheEntity) = 
        apiPhoneCacheDAO.delete(phoneCache)

    override suspend fun deletePhoneCacheByNumber(phoneNumber: String) = 
        apiPhoneCacheDAO.deleteByPhone(phoneNumber)

    override suspend fun deleteOldCache(timestamp: Long) = 
        apiPhoneCacheDAO.deleteOldCache(timestamp)

    override suspend fun deleteAllPhoneCache() = 
        apiPhoneCacheDAO.deleteAll()
}
