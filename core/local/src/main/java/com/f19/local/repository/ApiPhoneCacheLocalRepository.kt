package com.f19.local.repository

import com.f19.local.model.ApiPhoneCacheEntity
import kotlinx.coroutines.flow.Flow

interface ApiPhoneCacheLocalRepository {
    fun getAllPhoneCache(): Flow<List<ApiPhoneCacheEntity>?>
    suspend fun getPhoneCacheByNumber(phoneNumber: String): ApiPhoneCacheEntity?
    suspend fun isPhoneCached(phoneNumber: String): Boolean
    suspend fun getPhoneCacheByClassification(classification: String): List<ApiPhoneCacheEntity>
    suspend fun getPhoneCacheByUserId(userId: String): List<ApiPhoneCacheEntity>
    suspend fun insertPhoneCache(phoneCache: ApiPhoneCacheEntity)
    suspend fun insertAllPhoneCache(phoneCaches: List<ApiPhoneCacheEntity>)
    suspend fun updatePhoneCache(phoneCache: ApiPhoneCacheEntity)
    suspend fun updateTimestamp(phoneNumber: String, updatedAt: Long = System.currentTimeMillis())
    suspend fun deletePhoneCache(phoneCache: ApiPhoneCacheEntity)
    suspend fun deletePhoneCacheByNumber(phoneNumber: String)
    suspend fun deleteOldCache(timestamp: Long)
    suspend fun deleteAllPhoneCache()
}
