package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    
    @Query("SELECT * FROM profiles ORDER BY updatedAt DESC")
    fun getAllProfiles(): Flow<List<ProfileEntity>>
    
    @Query("SELECT * FROM profiles WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun getProfileByPhoneNumber(phoneNumber: String): ProfileEntity?
    
    @Query("SELECT * FROM profiles WHERE phoneNumber = :phoneNumber LIMIT 1")
    fun getProfileByPhoneNumberFlow(phoneNumber: String): Flow<ProfileEntity?>
    
    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: String): ProfileEntity?
    
    @Query("SELECT EXISTS(SELECT * FROM profiles WHERE phoneNumber = :phoneNumber)")
    suspend fun isPhoneNumberExists(phoneNumber: String): Boolean
    
    @Query("SELECT * FROM profiles WHERE updatedAt < :timestamp")
    suspend fun getExpiredProfiles(timestamp: Long): List<ProfileEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<ProfileEntity>)
    
    @Update
    suspend fun updateProfile(profile: ProfileEntity)
    
    @Query("UPDATE profiles SET updatedAt = :timestamp WHERE phoneNumber = :phoneNumber")
    suspend fun updateTimestamp(phoneNumber: String, timestamp: Long)
    
    @Query("UPDATE profiles SET userHaveReported = :userHaveReported, updatedAt = :timestamp WHERE phoneNumber = :phoneNumber")
    suspend fun updateUserHaveReported(phoneNumber: String, userHaveReported: Boolean?, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun deleteProfile(profile: ProfileEntity)
    
    @Query("DELETE FROM profiles WHERE phoneNumber = :phoneNumber")
    suspend fun deleteProfileByPhoneNumber(phoneNumber: String)
    
    @Query("DELETE FROM profiles WHERE updatedAt < :timestamp")
    suspend fun deleteExpiredProfiles(timestamp: Long)
    
    @Query("DELETE FROM profiles")
    suspend fun  deleteAllProfiles()
    
    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun getProfilesCount(): Int
    
    @Query("SELECT * FROM profiles WHERE updatedAt >= :timestamp ORDER BY updatedAt DESC")
    fun getProfilesUpdatedAfter(timestamp: Long): Flow<List<ProfileEntity>>
}
