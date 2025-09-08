package com.f19.local.repository.impl

import android.content.Context
import android.content.SharedPreferences
import com.f19.local.dao.FavoriteContactDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toEntityList
import com.f19.local.repository.FavoriteContactLocalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.f19.model.ContactLocal

class FavoriteContactLocalRepositoryImpl @Inject constructor(
    private val favoriteContactDAO: FavoriteContactDAO,
    private val context: Context
) : FavoriteContactLocalRepository {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("favorite_contact_prefs", Context.MODE_PRIVATE)
    private val FIRST_TIME_SETUP_KEY = "first_time_setup_complete"
    
    // Query operations
//    override suspend fun getAllFavoriteContacts(): Flow<List<ContactLocal>> {
//        return favoriteContactDAO.getAllFavoriteContacts().map { entities ->
//            entities.map { it.toContact() }
//        }
//    }
//
    override suspend fun getStarredFavoriteContacts(): Flow<List<ContactLocal>> {
        return favoriteContactDAO.getStarredFavoriteContacts().map { entities ->
            entities.map { it.toContact() }
        }
    }
    
    override suspend fun getFavoriteContactById(id: String): ContactLocal? {
        return favoriteContactDAO.getFavoriteContactById(id)?.toContact()
    }
    
    override suspend fun getFavoriteContactByPhone(phoneNumber: String): ContactLocal? {
        return favoriteContactDAO.getFavoriteContactByPhone(phoneNumber)?.toContact()
    }
    
    override suspend fun isPhoneNumberInFavorites(phoneNumber: String): Boolean {
        return favoriteContactDAO.isPhoneNumberInFavorites(phoneNumber)
    }
    
    override suspend fun getFavoriteContactCount(): Int {
        return favoriteContactDAO.getFavoriteContactCount()
    }

//    override suspend fun getStarredFavoriteContactCount(): Int {
//        TODO("Not yet implemented")
//    }

//    override suspend fun getStarredFavoriteContactCount(): Int {
//        return favoriteContactDAO.getStarredFavoriteContactCount()
//    }
    
    override suspend fun getLastUpdatedTime(): Long? {
        return favoriteContactDAO.getLastUpdatedTime()
    }
    
    // Insert operations
    override suspend fun insertFavoriteContact(contactLocal: ContactLocal) {
        favoriteContactDAO.insertFavoriteContact(contactLocal.toEntity())
    }
    
    override suspend fun insertAllFavoriteContacts(contactLocals: List<ContactLocal>) {
        favoriteContactDAO.insertAllFavoriteContacts(contactLocals.toEntityList())
    }
    
    // Update operations
    override suspend fun updateFavoriteContact(contactLocal: ContactLocal) {
        favoriteContactDAO.updateFavoriteContact(contactLocal.toEntity())
    }
    
//    override suspend fun updateStarredStatus(id: String, starred: Int) {
//        favoriteContactDAO.updateStarredStatus(id, starred)
//    }
//
//    override suspend fun updateOrderIndex(id: String, orderIndex: Int) {
//        favoriteContactDAO.updateOrderIndex(id, orderIndex)
//    }
//
    override suspend fun reorderFavoriteContacts(contactIds: List<String>) {
        contactIds.forEachIndexed { index, contactId ->
            favoriteContactDAO.updateOrderIndex(contactId, index)
        }
    }
    
    // Delete operations
    override suspend fun deleteFavoriteContact(contactLocal: ContactLocal) {
        favoriteContactDAO.deleteFavoriteContact(contactLocal.toEntity())
    }
    
    override suspend fun deleteFavoriteContactById(id: String) {
        favoriteContactDAO.deleteFavoriteContactById(id)
    }
    
    override suspend fun deleteFavoriteContactByPhone(phoneNumber: String) {
        favoriteContactDAO.deleteFavoriteContactByPhone(phoneNumber)
    }
    
    override suspend fun removeFavoriteContactByPhone(phoneNumber: String): Boolean {
        return try {
            // Kiểm tra xem số điện thoại có tồn tại trong favorites không
            val exists = favoriteContactDAO.isPhoneNumberInFavorites(phoneNumber)
            if (exists) {
                favoriteContactDAO.deleteFavoriteContactByPhone(phoneNumber)
                true // Xóa thành công
            } else {
                false // Không tìm thấy số điện thoại
            }
        } catch (e: Exception) {
            false // Xóa thất bại
        }
    }
    
    override suspend fun deleteAllFavoriteContacts() {
        favoriteContactDAO.deleteAllFavoriteContacts()
    }
    
    // Utility operations
    override suspend fun isFirstTimeSetup(): Boolean {
        return !prefs.getBoolean(FIRST_TIME_SETUP_KEY, false)
    }
    
    override suspend fun markFirstTimeSetupComplete() {
        prefs.edit().putBoolean(FIRST_TIME_SETUP_KEY, true).apply()
    }
} 