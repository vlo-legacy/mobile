package com.f19.message.data.repository

import com.f19.message.data.local.datasource.BlockPhoneNumberLocalDataSource
import com.f19.message.domain.repository.BlockPhoneNumberRepository
import javax.inject.Inject

class BlockPhoneNumberRepositoryImpl @Inject constructor(
    private val localDataSource: BlockPhoneNumberLocalDataSource,
) : BlockPhoneNumberRepository {
    override suspend fun getAllBlockedPhoneNumbers() = localDataSource.getBlockedPhoneNumbers()

    override suspend fun blockPhoneNumber(phoneNumber: String) = localDataSource.blockNumber(phoneNumber)

    override suspend fun unblockPhoneNumber(phoneNumber: String) = localDataSource.unblockNumber(phoneNumber)

    override suspend fun isPhoneNumberBlocked(phoneNumber: String) = localDataSource.isNumberBlocked(phoneNumber)
}