package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.ApiPhoneCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ApiPhoneCacheDAO {
    
    // Query operations
    @Query("SELECT * FROM api_phone_cache ORDER BY updated_at DESC")
    fun getAll(): Flow<List<ApiPhoneCacheEntity>?>
    
    @Query("SELECT * FROM api_phone_cache WHERE number = :phone")
    suspend fun getByPhone(phone: String): ApiPhoneCacheEntity?
    
    @Query("SELECT EXISTS(SELECT * FROM api_phone_cache WHERE number = :phone)")
    suspend fun isPhoneCached(phone: String): Boolean
    
    @Query("SELECT * FROM api_phone_cache WHERE classification = :classification")
    suspend fun getByClassification(classification: String): List<ApiPhoneCacheEntity>
    
    @Query("SELECT * FROM api_phone_cache WHERE user_id = :userId")
    suspend fun getByUserId(userId: String): List<ApiPhoneCacheEntity>
    
    // Insert operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(phoneCache: ApiPhoneCacheEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(phoneCaches: List<ApiPhoneCacheEntity>)
    
    // Update operations
    @Update
    suspend fun update(phoneCache: ApiPhoneCacheEntity)
    
    @Query("UPDATE api_phone_cache SET updated_at = :updatedAt WHERE number = :phone")
    suspend fun updateTimestamp(phone: String, updatedAt: Long = System.currentTimeMillis())
    
    // Delete operations
    @Delete
    suspend fun delete(phoneCache: ApiPhoneCacheEntity)
    
    @Query("DELETE FROM api_phone_cache WHERE number = :phone")
    suspend fun deleteByPhone(phone: String)
    
    @Query("DELETE FROM api_phone_cache WHERE created_at < :timestamp")
    suspend fun deleteOldCache(timestamp: Long)
    
    @Query("DELETE FROM api_phone_cache")
    suspend fun deleteAll()
}
