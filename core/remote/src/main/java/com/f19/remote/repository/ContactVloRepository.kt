package com.f19.remote.repository

import com.f19.model.request.CreateContactRequest
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.CreateFavoriteContactResponse
import com.f19.model.response.CreateMultipleFavoriteContactsResponse
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.model.response.RemoveFavoriteContactResponse

interface ContactVloRepository {
    suspend fun getBlockedContacts(page: Int = 0, size: Int = 10, sort: String = "phone"): GetBlockedContactsResponse

    suspend fun getFavoriteContacts(): GetFavoriteContactsResponse
    
    suspend fun createBlockedContact(request: CreateContactRequest): CreateBlockedContactResponse
    
    suspend fun createFavoriteContact(request: CreateContactRequest): CreateFavoriteContactResponse
    
    suspend fun createMultipleFavoriteContacts(requests: List<CreateContactRequest>): CreateMultipleFavoriteContactsResponse
    
    suspend fun removeBlockedContact(phone: String): RemoveBlockedContactResponse
    
    suspend fun removeFavoriteContact(phone: String): RemoveFavoriteContactResponse
} 