package com.f19.domain.usecase.call

import com.f19.model.BlockContact
import com.f19.model.response.GetSpamListResponse
import kotlinx.coroutines.flow.Flow

interface GetSpamListUseCase {
    suspend fun execute(): Result<GetSpamListResponse>
    suspend fun saveSpamList(blockContacts: List<BlockContact>)
    suspend fun getSpamList():Result<List<BlockContact>>
}