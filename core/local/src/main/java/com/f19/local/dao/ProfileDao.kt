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
    
    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: String): ProfileEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<ProfileEntity>)
    
    @Update
    suspend fun updateProfile(profile: ProfileEntity)
    
    @Delete
    suspend fun deleteProfile(profile: ProfileEntity)
    
    @Query("DELETE FROM profiles WHERE phoneNumber = :phoneNumber")
    suspend fun deleteProfileByPhoneNumber(phoneNumber: String)
    
    @Query("DELETE FROM profiles")
    suspend fun deleteAllProfiles()
    
    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun getProfilesCount(): Int
    
    @Query("SELECT * FROM profiles WHERE updatedAt >= :timestamp ORDER BY updatedAt DESC")
    fun getProfilesUpdatedAfter(timestamp: Long): Flow<List<ProfileEntity>>
}
