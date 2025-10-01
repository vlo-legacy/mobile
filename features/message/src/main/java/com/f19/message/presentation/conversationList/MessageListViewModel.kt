package com.f19.message.presentation.conversationList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.message.domain.repository.BlockPhoneNumberRepository
import com.f19.message.domain.repository.MessageRepository
import com.f19.message.domain.repository.PINLockRepository
import com.f19.model.common.Resource
import com.f19.model.common.onSuccess
import com.f19.model.message.ConversationDomainEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MessageListViewModel @Inject constructor(
    private val messageRepository: MessageRepository,
    private val blockPhoneNumberRepository: BlockPhoneNumberRepository,
    private val pinLockRepository: PINLockRepository,
) : ViewModel() {
    private val _selectedConversationFilterCriteria = MutableStateFlow(ConversationFilterCriteria.INBOX)
    val selectedConversationFilterCriteria = _selectedConversationFilterCriteria.asStateFlow()

    private val _conversation = MutableStateFlow<ConversationDomainEntity?>(null)
    val conversation = _conversation.asStateFlow()

    val isPINLockEnable = pinLockRepository.isPINLockEnabled()

    val paginatedConversation = selectedConversationFilterCriteria
        .flatMapLatest { filterCriteria ->
            messageRepository.getConversationPaginated(filterCriteria)
        }
        .cachedIn(viewModelScope)

    fun deleteMessage(conversations: Set<ConversationDomainEntity>) {
        val threadIds = conversations.map { it.threadId }.toSet()
        messageRepository.deleteConversationThread(threadIds)
    }

    fun onSelectConversationFilterCriteria(criteria: ConversationFilterCriteria) {
        _selectedConversationFilterCriteria.update { criteria }
    }

    fun blockListPhoneNumber(conversations: Set<ConversationDomainEntity>) {
        viewModelScope.launch {
            val phoneNumbers = conversations.map { it.address }.toSet()

            blockPhoneNumberRepository.blockListPhoneNumber(phoneNumbers)
        }
    }

    fun unblockListPhoneNumber(conversations: Set<ConversationDomainEntity>) {
        viewModelScope.launch {
            val phoneNumbers = conversations.map { it.address }.toSet()

            blockPhoneNumberRepository.unblockListPhoneNumber(phoneNumbers)
        }
    }

    fun processContact(contact: String) {
        viewModelScope.launch {
            val threadId = messageRepository.getThreadId(contact)
            val name = messageRepository.getContactNameByAddress(contact) ?: ""

            _conversation.value = ConversationDomainEntity(
                threadId = threadId,
                address = contact,
                snippet = "",
                date = 0,
                read = false,
                contactName = name,
                avatarUri = null,
                unreadCount = 0,
            )
        }
    }

}