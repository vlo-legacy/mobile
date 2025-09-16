package com.f19.message.data.repository

import com.f19.message.data.local.datasource.BlockPhoneNumberLocalDataSource
import com.f19.message.domain.repository.BlockPhoneNumberRepository
import com.f19.model.common.Resource
import javax.inject.Inject

class BlockPhoneNumberRepositoryImpl @Inject constructor(
    private val localDataSource: BlockPhoneNumberLocalDataSource,
) : BlockPhoneNumberRepository {
    override suspend fun getAllBlockedPhoneNumbers() = localDataSource.getBlockedPhoneNumbers()

    override suspend fun blockPhoneNumber(phoneNumber: String) = localDataSource.blockNumber(phoneNumber)
    override suspend fun blockListPhoneNumber(phoneNumbers: Set<String>) = localDataSource.blockListNumber(phoneNumbers)

    override suspend fun unblockPhoneNumber(phoneNumber: String) = localDataSource.unblockNumber(phoneNumber)
    override suspend fun unblockListPhoneNumber(phoneNumbers: Set<String>) = localDataSource.unblockListNumber(phoneNumbers)

    override suspend fun isPhoneNumberBlocked(phoneNumber: String) = localDataSource.isNumberBlocked(phoneNumber)
}