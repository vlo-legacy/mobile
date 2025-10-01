package com.f19.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.f19.local.model.BlockContactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockContactOffDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(blockContactEntity: BlockContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(blockContactEntities: List<BlockContactEntity>)

    @Query("SELECT * FROM blockContacts")
    fun getAll(): Flow<List<BlockContactEntity>?>

    @Query("DELETE FROM blockContacts")
    fun clearAll()

    @Query("SELECT EXISTS(SELECT * FROM blockContacts WHERE phone = :phone)")
    fun isPhoneBlocked(phone: String): Boolean

    @Query("SELECT * FROM blockContacts WHERE phone IN (:phones)")
    suspend fun getBlockedPhones(phones: List<String>): List<BlockContactEntity>
    
    @Query("SELECT * FROM blockContacts WHERE phone = :phone")
    suspend fun getByPhone(phone: String): BlockContactEntity?
    
    @Query("DELETE FROM blockContacts WHERE phone IN (:phones)")
    suspend fun deleteByPhones(phones: List<String>)
}