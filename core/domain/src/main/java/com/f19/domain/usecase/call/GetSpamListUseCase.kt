package com.f19.domain.usecase.call

import com.f19.model.BlockContact
import com.f19.model.common.Resource
import com.f19.model.response.SpamListDomainEntity

interface GetSpamListUseCase {
    suspend fun execute(
        version: String?,
        appVersion: String = "1.0.0",
        protectionLevel:String,
        page: Int = 0,
        size: Int = 100
    ): Resource<SpamListDomainEntity>
    suspend fun saveSpamList(blockContacts: List<BlockContact>)
    suspend fun getSpamList():Result<List<BlockContact>>
}