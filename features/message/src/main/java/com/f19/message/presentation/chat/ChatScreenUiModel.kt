package com.f19.message.presentation.chat

import com.f19.message.domain.entity.MessageDetailEntity
import com.f19.model.SimCardInfoDomainEntity

sealed class ChatScreenUiState(){
    abstract val isSendButtonEnabled: Boolean
    abstract val isSelectionMode: Boolean
    abstract val selectedItems: Set<MessageDetailEntity>

    data object Loading: ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = false
        override val isSelectionMode: Boolean = false
        override val selectedItems: Set<MessageDetailEntity> = emptySet()
    }
    data class ZeroSimState(
        override val isSelectionMode: Boolean = false,
        override val selectedItems: Set<MessageDetailEntity> = emptySet(),
    ): ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = false
    }
    data class OneSimState(
        val messageText: String = "",
        val isShortCode: Boolean,
        override val isSelectionMode: Boolean = false,
        override val selectedItems: Set<MessageDetailEntity> = emptySet(),
    ): ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = messageText.isNotBlank()
    }
    data class MultipleSimState(
        val messageText: String = "",
        val isShortCode: Boolean,
        val selectedSimCard: SimCardInfoDomainEntity,
        override val isSelectionMode: Boolean = false,
        override val selectedItems: Set<MessageDetailEntity> = emptySet(),
    ): ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = messageText.isNotBlank()
    }
}