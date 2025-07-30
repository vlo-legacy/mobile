package com.f19.domain.usecase.call

import com.f19.model.BlockContact
import com.f19.model.response.GetSpamListResponse
import kotlinx.coroutines.flow.Flow

interface GetSpamListUseCase {
    suspend fun execute(
        version: String = "1.0",
        appVersion: String = "1.0.0",
        protectionLevel:String,
        page: Int = 0,
        size: Int = 100
    ): Result<GetSpamListResponse>
    suspend fun saveSpamList(blockContacts: List<BlockContact>)
    suspend fun getSpamList():Result<List<BlockContact>>
}