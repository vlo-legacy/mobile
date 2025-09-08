package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.ViewProfileCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ViewProfileCacheDAO {
    
    // Query operations
    @Query("SELECT * FROM viewProfileCache WHERE phoneNumber = :phoneNumber")
    suspend fun getByPhoneNumber(phoneNumber: String): ViewProfileCacheEntity?
    
    @Query("SELECT * FROM viewProfileCache WHERE phoneNumber = :phoneNumber")
    fun getByPhoneNumberFlow(phoneNumber: String): Flow<ViewProfileCacheEntity?>
    
    @Query("SELECT EXISTS(SELECT * FROM viewProfileCache WHERE phoneNumber = :phoneNumber)")
    suspend fun isPhoneNumberExists(phoneNumber: String): Boolean
    
    @Query("SELECT * FROM viewProfileCache WHERE updatedAt < :timestamp")
    suspend fun getExpiredProfiles(timestamp: Long): List<ViewProfileCacheEntity>
    
    // Insert operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(viewProfileCache: ViewProfileCacheEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(viewProfileCacheList: List<ViewProfileCacheEntity>)
    
    // Update operations
    @Update
    suspend fun update(viewProfileCache: ViewProfileCacheEntity)
    
    @Query("UPDATE viewProfileCache SET updatedAt = :timestamp WHERE phoneNumber = :phoneNumber")
    suspend fun updateTimestamp(phoneNumber: String, timestamp: Long)
    
    @Query("UPDATE viewProfileCache SET userHaveReported = :userHaveReported, updatedAt = :timestamp WHERE phoneNumber = :phoneNumber")
    suspend fun updateUserHaveReported(phoneNumber: String, userHaveReported: Boolean?, timestamp: Long = System.currentTimeMillis())
    
    // Delete operations
    @Delete
    suspend fun delete(viewProfileCache: ViewProfileCacheEntity)
    
    @Query("DELETE FROM viewProfileCache WHERE phoneNumber = :phoneNumber")
    suspend fun deleteByPhoneNumber(phoneNumber: String)
    
    @Query("DELETE FROM viewProfileCache WHERE updatedAt < :timestamp")
    suspend fun deleteExpiredProfiles(timestamp: Long)
    
    @Query("DELETE FROM viewProfileCache")
    suspend fun deleteAll()
    
    // Utility operations
    @Query("SELECT COUNT(*) FROM viewProfileCache")
    suspend fun getCount(): Int
}
