package com.f19.remote.repository.impl

import com.f19.model.request.CreateContactRequest
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.CreateFavoriteContactResponse
import com.f19.model.response.CreateMultipleFavoriteContactsResponse
import com.f19.network.api.ContactVloApi
import com.f19.remote.repository.ContactVloRepository
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import com.f19.model.response.RemoveFavoriteContactResponse
import javax.inject.Inject

class ContactVloRepositoryImpl @Inject constructor(
    private val contactVloApi: ContactVloApi
) : ContactVloRepository {
    
    override suspend fun getBlockedContacts(
        page: Int,
        size: Int,
        sort: String
    ): GetBlockedContactsResponse {
        return contactVloApi.getBlockedContacts(page, size, sort)
    }

    override suspend fun getFavoriteContacts(): GetFavoriteContactsResponse =
        contactVloApi.getFavoriteContacts()
        
    override suspend fun createBlockedContact(request: CreateContactRequest): CreateBlockedContactResponse =
        contactVloApi.createBlockedContact(request)
        
    override suspend fun createFavoriteContact(request: CreateContactRequest): CreateFavoriteContactResponse =
        contactVloApi.createFavoriteContact(request)
        
    override suspend fun createMultipleFavoriteContacts(requests: List<CreateContactRequest>): CreateMultipleFavoriteContactsResponse =
        contactVloApi.createMultipleFavoriteContacts(requests)
        
    override suspend fun removeBlockedContact(phone: String): RemoveBlockedContactResponse =
        contactVloApi.removeBlockedContact(phone)
        
    override suspend fun removeFavoriteContact(phone: String): RemoveFavoriteContactResponse =
        contactVloApi.removeFavoriteContact(phone)
} 