package com.f19.local.repository.impl

import com.f19.local.dao.ContactVloBlockDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toEntityList
import com.f19.local.mapper.toModel
import com.f19.local.mapper.toModelList
import com.f19.local.repository.ContactVloBlockRepository
import com.f19.model.response.BlockedContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ContactVloBlockRepositoryImpl @Inject constructor(
    private val contactVloBlockDAO: ContactVloBlockDAO
) : ContactVloBlockRepository {
    
    // Query operations
    override suspend fun getAllContacts(): Flow<List<BlockedContact>?> {
        return contactVloBlockDAO.getAll().map { contactList ->
            contactList?.toModelList()
        }
    }
    
    override suspend fun getBlockedContacts(): Flow<List<BlockedContact>?> {
        return contactVloBlockDAO.getBlockedContacts().map { contactList ->
            contactList?.toModelList()
        }
    }
    
    override suspend fun getFavoriteContacts(): Flow<List<BlockedContact>?> {
        return contactVloBlockDAO.getFavoriteContacts().map { contactList ->
            contactList?.toModelList()
        }
    }
    
    override suspend fun getContactById(id: String): BlockedContact? {
        return contactVloBlockDAO.getById(id)?.toModel()
    }
    
    override suspend fun getContactByPhone(phone: String): BlockedContact? {
        return contactVloBlockDAO.getByPhone(phone)?.toModel()
    }
    
    override suspend fun isPhoneBlocked(phone: String): Boolean {
        return contactVloBlockDAO.isPhoneBlocked(phone)
    }
    
    // Insert operations
    override suspend fun insertContact(contact: BlockedContact) {
        contactVloBlockDAO.insert(contact.toEntity())
    }
    
    override suspend fun insertAllContacts(contacts: List<BlockedContact>) {
        contactVloBlockDAO.insertAll(contacts.toEntityList())
    }
    
    // Update operations
    override suspend fun updateContact(contact: BlockedContact) {
        contactVloBlockDAO.update(contact.toEntity())
    }
    
    override suspend fun updateBlockedStatus(id: String, blocked: Boolean) {
        contactVloBlockDAO.updateBlockedStatus(id, blocked)
    }
    
    override suspend fun updateFavoriteStatus(id: String, favorite: Boolean) {
        contactVloBlockDAO.updateFavoriteStatus(id, favorite)
    }
    
    // Delete operations
    override suspend fun deleteContact(contact: BlockedContact) {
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
    
    override suspend fun getBlockedCount(): Int {
        return contactVloBlockDAO.getBlockedCount()
    }
    
    override suspend fun getFavoriteCount(): Int {
        return contactVloBlockDAO.getFavoriteCount()
    }
    
    // Cache operations
    override suspend fun clearCache() {
        deleteAllContacts()
    }
} 