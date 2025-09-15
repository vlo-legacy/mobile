package com.f19.message.domain.usecase

import androidx.paging.PagingData
import com.f19.domain.usecase.search.SearchSmsUseCase
import com.f19.message.domain.repository.MessageRepository
import com.f19.model.message.ConversationDomainEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchSmsUseCaseIml @Inject constructor(private val repository: MessageRepository): SearchSmsUseCase {
    override fun searchSmsPaginated(query: String): Flow<PagingData<ConversationDomainEntity>> =
        repository.searchConversationPaginated(query = query)
}