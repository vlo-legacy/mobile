package com.f19.domain.usecase.search

import androidx.paging.PagingData
import com.f19.model.message.ConversationDomainEntity
import kotlinx.coroutines.flow.Flow

interface SearchSmsUseCase {
    fun searchSmsPaginated(query: String): Flow<PagingData<ConversationDomainEntity>>
}