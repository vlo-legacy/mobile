package com.f19.domain.usecase.contact

import com.f19.model.request.CreateBlockContactRequest
import com.f19.model.request.CreateContactRequest
import com.f19.model.response.BlockedContact
import com.f19.model.response.BlockedContactToDB
import com.f19.model.response.CreateBlockedContactResponse
import com.f19.model.response.GetBlockedContactsResponse
import com.f19.model.response.RemoveBlockedContactResponse
import kotlinx.coroutines.flow.Flow

interface GetBlockedContactsUseCase {
    suspend fun execute(page: Int = 0, size: Int = 10): Result<GetBlockedContactsResponse>
    suspend fun saveBlockedContacts(contacts: List<BlockedContactToDB>)
    suspend fun getBlockedContacts(): Result<List<BlockedContactToDB>>
    suspend fun getBlockedContactsFlow(): Flow<List<BlockedContactToDB>?>
    suspend fun createBlockedContact(request: CreateBlockContactRequest): Result<CreateBlockedContactResponse>
    suspend fun removeBlockedContact(phone: String): Result<RemoveBlockedContactResponse>
} 