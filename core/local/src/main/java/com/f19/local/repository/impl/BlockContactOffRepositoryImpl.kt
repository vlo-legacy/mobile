package com.f19.local.repository.impl

import com.f19.local.dao.BlockContactOffDAO
import com.f19.local.mapper.toEntity
import com.f19.local.mapper.toModel
import com.f19.local.repository.BlockContactOffRepository
import com.f19.model.BlockContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.f19.local.mapper.toEntityList
import com.f19.model.BlockStatus
import kotlin.collections.map

class BlockContactOffRepositoryImpl @Inject constructor(
    private val blockContactOffDAO: BlockContactOffDAO

) : BlockContactOffRepository {
    override suspend fun saveBlockContact(blockContact: BlockContact) {
        blockContactOffDAO.insert(blockContact.toEntity())
    }

    override suspend fun getAllBlockContact(): Flow<List<BlockContact>?> {
        return blockContactOffDAO.getAll().map { blockContactList -> blockContactList?.map { it.toModel() } }
    }

    override suspend fun saveAllBlockContact(blockContacts: List<BlockContact>) {
        blockContactOffDAO.insertAll(blockContacts.toEntityList())
    }

    override suspend fun clearBlockContact() {
        blockContactOffDAO.clearAll()
    }

    override suspend fun clearCache() {
        clearBlockContact()
    }

    override suspend fun getBlockStatusForPhones(phones: List<String>): List<BlockStatus> {
        val blockedContacts = blockContactOffDAO.getBlockedPhones(phones)
        val blockedContactsMap = blockedContacts.associateBy { it.phone }
        return phones.map { phone ->
            val entity = blockedContactsMap[phone]
            if (entity != null) {
                BlockStatus(
                    phone = entity.phone,
                    name = entity.name,
                    spamType = entity.spamType,
                    countryCode = entity.countryCode,
                    isBlocked = true
                )
            } else {
                BlockStatus(
                    phone = phone,
                    name = null,
                    spamType = "",
                    countryCode = "",
                    isBlocked = false
                )
            }
        }
    }
}