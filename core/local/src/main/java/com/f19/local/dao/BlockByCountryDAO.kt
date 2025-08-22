package com.f19.local.dao

import androidx.room.*
import com.f19.local.model.BlockByCountryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockByCountryDAO {
    
    // Query operations
    @Query("SELECT * FROM blockByCountry ORDER BY createdAt DESC")
    fun getAll(): Flow<List<BlockByCountryEntity>?>
    
    @Query("SELECT * FROM blockByCountry WHERE id = :id")
    suspend fun getById(id: String): BlockByCountryEntity?
    
    @Query("SELECT * FROM blockByCountry WHERE phoneCode = :phoneCode")
    suspend fun getByPhoneCode(phoneCode: String): BlockByCountryEntity?
    
    @Query("SELECT EXISTS(SELECT * FROM blockByCountry WHERE countryCode = :phoneCode)")
    suspend fun isPhoneCodeExists(phoneCode: String): Boolean
    
    // Insert operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(blockByCountry: BlockByCountryEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(blockByCountryList: List<BlockByCountryEntity>)
    
    // Update operations
    @Update
    suspend fun update(blockByCountry: BlockByCountryEntity)
    
    // Delete operations
    @Delete
    suspend fun delete(blockByCountry: BlockByCountryEntity)
    
    @Query("DELETE FROM blockByCountry WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("DELETE FROM blockByCountry WHERE phoneCode = :phoneCode")
    suspend fun deleteByPhoneCode(phoneCode: String)
    
    @Query("DELETE FROM blockByCountry")
    suspend fun deleteAll()
    
    // Utility operations
    @Query("SELECT COUNT(*) FROM blockByCountry")
    suspend fun getCount(): Int
} 