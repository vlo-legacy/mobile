package com.f19.message.presentation.chat

import androidx.compose.ui.util.fastDistinctBy
import androidx.compose.ui.util.fastFilter
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.insertHeaderItem
import androidx.paging.insertSeparators
import androidx.paging.map
import com.f19.common.utils.ShortCodeUtils
import com.f19.local.repository.CallLogRepository
import com.f19.message.data.repository.MessageRepositoryImpl.Companion.MESSAGE_PAGE_SIZE
import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.message.domain.repository.MessageRepository
import com.f19.message.domain.repository.BlockPhoneNumberRepository
import com.f19.message.presentation.ConversationEvent
import com.f19.message.presentation.ConversationEventBus
import com.f19.model.SimCardInfoDomainEntity
import com.f19.model.common.Resource
import com.f19.model.common.onError
import com.f19.model.common.onSuccess
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

@HiltViewModel(assistedFactory = MessageDetailViewModel.MessageDetailViewModelFactory::class)
class MessageDetailViewModel @AssistedInject constructor(
    @Assisted private val threadId: Long,
    @Assisted private val recipientAddress: String,
    private val messageRepository: MessageRepository,
    private val callLogRepository: CallLogRepository,
    private val blockPhoneNumberRepository: BlockPhoneNumberRepository,
) : ViewModel() {
    val isShortCode = ShortCodeUtils.isShortCode(recipientAddress)

    private val _availableSimCard = MutableStateFlow<Resource<List<SimCardInfoDomainEntity>>>(Resource.idle())
    val availableSimCard = _availableSimCard.asStateFlow()

    private val _chatUiState = MutableStateFlow<ChatScreenUiState>(ChatScreenUiState.Loading)
    val chatUiState = _chatUiState.asStateFlow()

    private val cachedMessageList = MutableStateFlow(emptyList<MessageDetailEntity>())
    private val retryMessageIdSet = MutableStateFlow(emptySet<Long>())

    private val _isNumberBlocked = MutableStateFlow<Resource<Boolean>>(Resource.idle())
    val isNumberBlocked = _isNumberBlocked.asStateFlow()

    init {
        markMessagesAsRead(threadId)
        getAvailableSimCardInfo()
        checkBlockStatus()
    }

    suspend fun getContactId(phoneNumber: String) = messageRepository.getContactIdByAddress(phoneNumber) ?: 0L

    val messagePaginated = combine(
        Pager(
            config = PagingConfig(
                pageSize = MESSAGE_PAGE_SIZE,
                prefetchDistance = MESSAGE_PAGE_SIZE / 2,
                initialLoadSize = MESSAGE_PAGE_SIZE,
            ),
            pagingSourceFactory = {
                cachedMessageList.value = emptyList()
                retryMessageIdSet.value = emptySet()

                messageRepository.getMessagePagingSource(threadId)
            }
        )
            .flow
            .cachedIn(viewModelScope),
        cachedMessageList,
        retryMessageIdSet
    ) { pagingData, cachedList, retryIdSet ->
        var modifiedPagingData = pagingData.filter { it.id !in retryIdSet }
        cachedList.fastForEach { message ->
            modifiedPagingData = modifiedPagingData.insertHeaderItem(item = message)
        }
        modifiedPagingData
            .map { messageEntity ->
                MessageUiModel.MessageItem(
                    messageEntity = messageEntity,
                    simType = if (availableSimCard.value.dataOrNull.orEmpty().size > 1) {
                        val simSlot = availableSimCard.value.dataOrNull?.find { simCardInfoDomainEntity ->
                            simCardInfoDomainEntity.subscriptionId == messageEntity.subscriptionId
                        }?.simSlotIndex
                        when (simSlot) {
                            0 -> MessageUiModel.MessageItem.SIMType.SIM1
                            1 -> MessageUiModel.MessageItem.SIMType.SIM2
                            else -> MessageUiModel.MessageItem.SIMType.NONE
                        }
                    } else MessageUiModel.MessageItem.SIMType.NONE,
                )
            }
            .insertSeparators { before, after ->
                if (before == null) return@insertSeparators null
                if (after == null) return@insertSeparators MessageUiModel.DateSeparator(before.messageEntity.date)

                val cal = Calendar.getInstance()
                cal.timeInMillis = before.messageEntity.date
                val beforeDay = cal.get(Calendar.DAY_OF_YEAR)
                val beforeYear = cal.get(Calendar.YEAR)
                cal.timeInMillis = after.messageEntity.date
                val afterDay = cal.get(Calendar.DAY_OF_YEAR)
                val afterYear = cal.get(Calendar.YEAR)
                if (beforeDay != afterDay || beforeYear != afterYear) {
                    return@insertSeparators MessageUiModel.DateSeparator(before.messageEntity.date)
                }

                return@insertSeparators null
            }
    }

    fun updateMessageText(text: String) {
        when (val state = chatUiState.value) {
            is ChatScreenUiState.Loading, is ChatScreenUiState.ZeroSimState -> return
            is ChatScreenUiState.OneSimState -> {
                _chatUiState.update {
                    state.copy(messageText = text)
                }
            }

            is ChatScreenUiState.MultipleSimState -> {
                _chatUiState.update {
                    state.copy(messageText = text)
                }
            }
        }
    }

    fun sendMessage() {
        val messageBody = when (val state = chatUiState.value) {
            is ChatScreenUiState.Loading, is ChatScreenUiState.ZeroSimState -> return
            is ChatScreenUiState.OneSimState -> state.messageText.trim()
            is ChatScreenUiState.MultipleSimState -> state.messageText.trim()
        }
        if (messageBody.isEmpty()) return

        updateMessageText("")
        val now = System.currentTimeMillis()
        cachedMessageList.update { currentList ->
            val newMessage = MessageDetailEntity(
                id = now,
                threadId = threadId,
                address = recipientAddress,
                body = messageBody,
                date = now,
                direction = MessageDetailEntity.Direction.OUTGOING,
                read = true,
                status = MessageDetailEntity.Status.PENDING,
                subscriptionId = (chatUiState.value as? ChatScreenUiState.MultipleSimState)?.selectedSimCard?.subscriptionId ?: 0,
            )
            (currentList + newMessage).fastDistinctBy { it.id }
        }
        viewModelScope.launch {
            messageRepository
                .sendNewSms(
                    address = recipientAddress,
                    messageBody = messageBody,
                    subscriptionId = (chatUiState.value as? ChatScreenUiState.MultipleSimState)?.selectedSimCard?.subscriptionId
                )
                .onSuccess {
                    val messageId = it
                    cachedMessageList.update { currentList ->
                        currentList.map { message ->
                            if (message.id == now)
                                message.copy(id = messageId)
                            else
                                message
                        }.fastDistinctBy { message -> message.id }
                    }
                }
        }
    }

    fun resendMessage(message: MessageDetailEntity) {
        cachedMessageList.update { currentList ->
            (currentList.fastFilter { it.id != message.id } + message.copy(
                date = System.currentTimeMillis(),
                status = MessageDetailEntity.Status.PENDING
            )).fastDistinctBy { it.id }
        }
        retryMessageIdSet.update { currentSet ->
            currentSet + message.id
        }
        viewModelScope.launch {
            messageRepository.retrySms(message)
        }
    }

    fun onMessageStatusChanged(messageId: Long, newStatus: MessageDetailEntity.Status) {
        cachedMessageList.update { currentList ->
            currentList.map { message ->
                if (message.id == messageId)
                    message.copy(status = newStatus)
                else
                    message
            }.fastDistinctBy { message -> message.id }
        }
    }

    fun onSelectSimCard() {
        val state = chatUiState.value as? ChatScreenUiState.MultipleSimState ?: return
        val simCardList = availableSimCard.value.dataOrNull.orEmpty()
        if (simCardList.isEmpty()) return
        val currentSimCard = (chatUiState.value as ChatScreenUiState.MultipleSimState).selectedSimCard
        val currentSimCardIndex = simCardList.indexOfFirst { it.subscriptionId == currentSimCard.subscriptionId }
        val nextSimCardIndex = (currentSimCardIndex + 1) % simCardList.size
        val simCardInfoDomainEntity = simCardList[nextSimCardIndex]
        _chatUiState.update {
            state.copy(selectedSimCard = simCardInfoDomainEntity)
        }
    }

    private fun markMessagesAsRead(threadId: Long) {
        viewModelScope.launch {
            messageRepository.markThreadAsRead(threadId)
        }
    }

    private fun getAvailableSimCardInfo() {
        _availableSimCard.value = Resource.loading()
        viewModelScope.launch(Dispatchers.IO) {
            val simCardList = callLogRepository.getAllAvailableSimCardInfo()
            _availableSimCard.value = simCardList
            simCardList
                .onSuccess {
                    _chatUiState.value = when (it.size) {
                        0 -> ChatScreenUiState.ZeroSimState()
                        1 -> ChatScreenUiState.OneSimState(isShortCode = isShortCode)
                        else -> {
                            val selectedSim = getLastMessageSimCard(it)
                            ChatScreenUiState.MultipleSimState(
                                selectedSimCard = selectedSim,
                                isShortCode = isShortCode
                            )
                        }
                    }
                }
                .onError {
                    _chatUiState.value = ChatScreenUiState.OneSimState(isShortCode = isShortCode)
                }
        }
    }

    private suspend fun getLastMessageSimCard(availableSimCards: List<SimCardInfoDomainEntity>): SimCardInfoDomainEntity {
        val lastMessage = messageRepository.getLastMessageByThreadId(threadId)
        return lastMessage?.let { message ->
            availableSimCards.find { it.subscriptionId == message.subscriptionId }
        } ?: availableSimCards[0]
    }

    private fun checkBlockStatus() {
        _isNumberBlocked.value = Resource.loading()
        viewModelScope.launch {
            _isNumberBlocked.value = blockPhoneNumberRepository.isPhoneNumberBlocked(recipientAddress)
        }
    }

    fun blockPhoneNumber() {
        viewModelScope.launch {
            val result = blockPhoneNumberRepository.blockPhoneNumber(recipientAddress)
            result.onSuccess {
                _isNumberBlocked.value = Resource.success(true)
            }
        }
    }

    fun unblockPhoneNumber() {
        viewModelScope.launch {
            val result = blockPhoneNumberRepository.unblockPhoneNumber(recipientAddress)
            result.onSuccess {
                _isNumberBlocked.value = Resource.success(false)
            }
        }
    }

    fun deleteConversation() {
        messageRepository.deleteConversationThread(setOf(threadId))
    }

    private fun deleteMessages(messages: List<MessageDetailEntity>) {
        val messageIds = messages.map { it.id }
        messageRepository.deleteMessages(messageIds)
    }

    fun enterSelectionMode(message: MessageDetailEntity) {
        when (val state = chatUiState.value) {
            is ChatScreenUiState.ZeroSimState -> {
                _chatUiState.update {
                    state.copy(
                        isSelectionMode = true,
                        selectedItems = setOf(message)
                    )
                }
            }
            is ChatScreenUiState.OneSimState -> {
                _chatUiState.update {
                    state.copy(
                        isSelectionMode = true,
                        selectedItems = setOf(message)
                    )
                }
            }
            is ChatScreenUiState.MultipleSimState -> {
                _chatUiState.update {
                    state.copy(
                        isSelectionMode = true,
                        selectedItems = setOf(message)
                    )
                }
            }
            else -> return
        }
    }

    fun exitSelectionMode() {
        when (val state = chatUiState.value) {
            is ChatScreenUiState.ZeroSimState -> {
                _chatUiState.update {
                    state.copy(
                        isSelectionMode = false,
                        selectedItems = emptySet()
                    )
                }
            }
            is ChatScreenUiState.OneSimState -> {
                _chatUiState.update {
                    state.copy(
                        isSelectionMode = false,
                        selectedItems = emptySet()
                    )
                }
            }
            is ChatScreenUiState.MultipleSimState -> {
                _chatUiState.update {
                    state.copy(
                        isSelectionMode = false,
                        selectedItems = emptySet()
                    )
                }
            }
            else -> return
        }
    }

    fun toggleMessageSelection(message: MessageDetailEntity) {
        when (val state = chatUiState.value) {
            is ChatScreenUiState.ZeroSimState,
            is ChatScreenUiState.OneSimState,
            is ChatScreenUiState.MultipleSimState -> {
                val existingMessage = state.selectedItems.find { it.id == message.id }
                val newSelectedItems = if (existingMessage != null) {
                    state.selectedItems - existingMessage
                } else {
                    state.selectedItems + message
                }
                _chatUiState.update {
                    when (state) {
                        is ChatScreenUiState.ZeroSimState -> state.copy(
                            selectedItems = newSelectedItems,
                            isSelectionMode = newSelectedItems.isNotEmpty()
                        )
                        is ChatScreenUiState.OneSimState -> state.copy(
                            selectedItems = newSelectedItems,
                            isSelectionMode = newSelectedItems.isNotEmpty()
                        )
                        is ChatScreenUiState.MultipleSimState -> state.copy(
                            selectedItems = newSelectedItems,
                            isSelectionMode = newSelectedItems.isNotEmpty()
                        )
                        else -> state
                    }
                }
            }
            else -> return
        }
    }

    fun deleteSelectedMessages() {
        val selectedMessages = when (val state = chatUiState.value) {
            is ChatScreenUiState.ZeroSimState -> state.selectedItems
            is ChatScreenUiState.OneSimState -> state.selectedItems
            is ChatScreenUiState.MultipleSimState -> state.selectedItems
            else -> emptySet()
        }

        if (selectedMessages.isNotEmpty()) {
            deleteMessages(selectedMessages.toList())
            exitSelectionMode()
        }
    }

    @AssistedFactory
    interface MessageDetailViewModelFactory {
        fun create(threadId: Long, recipientAddress: String): MessageDetailViewModel
    }
}