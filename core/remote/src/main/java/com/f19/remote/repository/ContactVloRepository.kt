package com.f19.remote.repository

import com.f19.model.request.CreateBlockedContactRequest
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse

interface ContactVloRepository {
    suspend fun getBlockedContacts(page: Int = 0, size: Int = 10, sort: String = "phone"): GetBlockedContactsResponse

    suspend fun getFavoriteContacts(): GetFavoriteContactsResponse
    
    suspend fun createBlockedContact(request: CreateBlockedContactRequest): CreateBlockedContactResponse
    
    suspend fun removeBlockedContact(phone: String): RemoveBlockedContactResponse
} 