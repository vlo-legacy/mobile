package com.f19.local.repository

import com.f19.local.dao.BlockBySerialDAO
import com.f19.local.model.BlockBySerialEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface BlockBySerialLocalRepository {
    fun getAllSerials(): Flow<List<BlockBySerialEntity>?>
    suspend fun getSerialById(id: String): BlockBySerialEntity?
    suspend fun getSerialByBlockValue(blockValue: String): BlockBySerialEntity?
    suspend fun isBlockValueExists(blockValue: String): Boolean
    suspend fun isPhoneContainsBlockValue(phoneNumber: String): Boolean
    suspend fun insertSerial(serial: BlockBySerialEntity)
    suspend fun insertAllSerials(serials: List<BlockBySerialEntity>)
    suspend fun updateSerial(serial: BlockBySerialEntity)
    suspend fun deleteSerial(serial: BlockBySerialEntity)
    suspend fun deleteSerialById(id: String)
    suspend fun deleteSerialByBlockValue(blockValue: String)
    suspend fun deleteAllSerials()
    suspend fun getSerialsCount(): Int
    suspend fun deleteByIdToDelete(id: String)
}
