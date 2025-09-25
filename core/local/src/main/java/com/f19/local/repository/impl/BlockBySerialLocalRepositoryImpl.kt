package com.f19.local.repository.impl

import com.f19.local.dao.BlockBySerialDAO
import com.f19.local.model.BlockBySerialEntity
import com.f19.local.repository.BlockBySerialLocalRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BlockBySerialLocalRepositoryImpl @Inject constructor(
    private val blockBySerialDAO: BlockBySerialDAO
) : BlockBySerialLocalRepository {
    
    override fun getAllSerials(): Flow<List<BlockBySerialEntity>?> {
        return blockBySerialDAO.getAll()
    }
    
    override suspend fun getSerialById(id: String): BlockBySerialEntity? {
        return blockBySerialDAO.getById(id)
    }
    
    override suspend fun getSerialByBlockValue(blockValue: String): BlockBySerialEntity? {
        return blockBySerialDAO.getByBlockValue(blockValue)
    }
    
    override suspend fun isBlockValueExists(blockValue: String): Boolean {
        return blockBySerialDAO.isBlockValueExists(blockValue)
    }
    
    override suspend fun isPhoneContainsBlockValue(phoneNumber: String): Boolean {
        return blockBySerialDAO.isPhoneContainsBlockValue(phoneNumber)
    }
    
    override suspend fun insertSerial(serial: BlockBySerialEntity) {
        blockBySerialDAO.insert(serial)
    }
    
    override suspend fun insertAllSerials(serials: List<BlockBySerialEntity>) {
        blockBySerialDAO.insertAll(serials)
    }
    
    override suspend fun updateSerial(serial: BlockBySerialEntity) {
        blockBySerialDAO.update(serial)
    }
    
    override suspend fun deleteSerial(serial: BlockBySerialEntity) {
        blockBySerialDAO.delete(serial)
    }
    
    override suspend fun deleteSerialById(id: String) {
        blockBySerialDAO.deleteById(id)
    }
    
    override suspend fun deleteSerialByBlockValue(blockValue: String) {
        blockBySerialDAO.deleteByBlockValue(blockValue)
    }
    
    override suspend fun deleteAllSerials() {
        blockBySerialDAO.deleteAll()
    }
    
    override suspend fun getSerialsCount(): Int {
        return blockBySerialDAO.getCount()
    }

    override suspend fun deleteByIdToDelete(id: String) {
        blockBySerialDAO.deleteByIdToDeleteValue(id)
    }
}
