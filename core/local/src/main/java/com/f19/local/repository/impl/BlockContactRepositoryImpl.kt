package com.f19.local.repository.impl

import com.f19.local.dao.BlockContactDAO
import com.f19.local.mapper.toModel
import com.f19.local.repository.BlockContactRepository
import com.f19.model.BlockContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.collections.forEach
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toEntityList
import com.f19.local.mapper.toModel
import kotlin.collections.map

class BlockContactRepositoryImpl @Inject constructor(
    private val blockContactDAO: BlockContactDAO

) : BlockContactRepository {
    override suspend fun getAllBlockContact(): Flow<List<BlockContact>?> {
        return blockContactDAO.getAll().map { blockContactList -> blockContactList?.map { it.toModel() } }
    }

    override suspend fun saveAllBlockContact(blockContacts: List<BlockContact>) {
        blockContactDAO.insertAll(blockContacts.toEntityList())
    }

    override suspend fun clearBlockContact() {
        blockContactDAO.clearAll()
    }

    override suspend fun clearCache() {
        clearBlockContact()
    }
}