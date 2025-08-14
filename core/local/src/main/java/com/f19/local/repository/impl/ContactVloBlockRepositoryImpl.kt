package com.f19.local.repository.impl

import com.f19.local.dao.ContactVloBlockDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toEntityList
import com.f19.local.mapper.toModel
import com.f19.local.mapper.toModelList
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.model.response.BlockedContactToDB
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ContactVloBlockRepositoryImpl @Inject constructor(
    private val contactVloBlockDAO: ContactVloBlockDAO
) : ContactVloBlockRepository {
    
    // Query operations
    override suspend fun getAllContacts(): Flow<List<BlockedContactToDB>?> {
        return contactVloBlockDAO.getAll().map { contactList ->
            contactList?.toModelList()
        }
    }
    
    override suspend fun getBlockedContacts(): Flow<List<BlockedContactToDB>?> {
        return contactVloBlockDAO.getBlockedContacts().map { contactList ->
            contactList?.toModelList()
        }
    }
    
    override suspend fun getBlockedContactsByBlockCount(): Flow<List<BlockedContactToDB>?> {
        return contactVloBlockDAO.getBlockedContactsByBlockCount().map { contactList ->
            contactList?.toModelList()
        }
    }
    
    override suspend fun getBlockedContactsByCreatedAt(): Flow<List<BlockedContactToDB>?> {
        return contactVloBlockDAO.getBlockedContactsByCreatedAt().map { contactList ->
            contactList?.toModelList()
        }
    }
    
    override suspend fun getContactById(id: String): BlockedContactToDB? {
        return contactVloBlockDAO.getById(id)?.toModel()
    }
    
    override suspend fun getContactByPhone(phone: String): BlockedContactToDB? {
        return contactVloBlockDAO.getByPhone(phone)?.toModel()
    }
    
    override suspend fun isPhoneBlocked(phone: String): Boolean {
        return contactVloBlockDAO.isPhoneBlocked(phone)
    }
    
    // Insert operations
    override suspend fun insertContact(contact: BlockedContactToDB) {
        contactVloBlockDAO.insert(contact.toEntity())
    }
    
    override suspend fun insertAllContacts(contacts: List<BlockedContactToDB>) {
        contactVloBlockDAO.insertAll(contacts.toEntityList())
    }
    
    // Update operations
    override suspend fun updateContact(contact: BlockedContactToDB) {
        contactVloBlockDAO.update(contact.toEntity())
    }
    
    override suspend fun incrementBlockCount(id: String) {
        contactVloBlockDAO.incrementBlockCount(id)
    }
    
    override suspend fun updateTimestamp(id: String) {
        contactVloBlockDAO.updateTimestamp(id)
    }
    
    // Delete operations
    override suspend fun deleteContact(contact: BlockedContactToDB) {
        contactVloBlockDAO.delete(contact.toEntity())
    }
    
    override suspend fun deleteContactById(id: String) {
        contactVloBlockDAO.deleteById(id)
    }
    
    override suspend fun deleteContactByPhone(phone: String) {
        contactVloBlockDAO.deleteByPhone(phone)
    }
    
    override suspend fun deleteAllContacts() {
        contactVloBlockDAO.deleteAll()
    }
    
    // Utility operations
    override suspend fun getContactCount(): Int {
        return contactVloBlockDAO.getCount()
    }
    
    override suspend fun getTotalBlockCount(): Int? {
        return contactVloBlockDAO.getTotalBlockCount()
    }
    
    override suspend fun getAverageBlockCount(): Double? {
        return contactVloBlockDAO.getAverageBlockCount()
    }
    
    override suspend fun getMaxBlockCount(): Int? {
        return contactVloBlockDAO.getMaxBlockCount()
    }
    

    
    // Cache operations
    override suspend fun clearCache() {
        deleteAllContacts()
    }
} 