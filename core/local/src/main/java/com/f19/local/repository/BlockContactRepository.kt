package com.f19.local.repository

import com.f19.model.BlockContact
import com.f19.model.Quote
import kotlinx.coroutines.flow.Flow


interface BlockContactRepository {
    suspend fun getAllBlockContact(): Flow<List<BlockContact>?>

    suspend fun saveAllBlockContact(blockContacts: List<BlockContact>)

    suspend fun clearBlockContact()

    suspend fun clearCache()
}