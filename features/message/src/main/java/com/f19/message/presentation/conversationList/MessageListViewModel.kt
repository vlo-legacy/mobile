package com.f19.message.presentation.conversationList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.message.domain.repository.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MessageListViewModel @Inject constructor(
    private val messageRepository: MessageRepository,
) : ViewModel() {
    private val _selectedConversationFilterCriteria = MutableStateFlow(ConversationFilterCriteria.INBOX)
    val selectedConversationFilterCriteria = _selectedConversationFilterCriteria.asStateFlow()

    val paginatedConversation = selectedConversationFilterCriteria
        .flatMapLatest { filterCriteria ->
            messageRepository.getConversationPaginated(filterCriteria)
        }
        .cachedIn(viewModelScope)

    fun deleteMessage(threadIds: Set<Long>) = messageRepository.deleteConversationThread(threadIds)

    fun onSelectConversationFilterCriteria(criteria: ConversationFilterCriteria) {
        _selectedConversationFilterCriteria.update { criteria }
    }
}