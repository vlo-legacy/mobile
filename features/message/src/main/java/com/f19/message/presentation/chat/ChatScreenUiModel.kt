package com.f19.message.presentation.chat

import com.f19.model.SimCardInfoDomainEntity

sealed class ChatScreenUiState(){
    abstract val isSendButtonEnabled: Boolean
    
    data object Loading: ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = false
    }
    data object ZeroSimState: ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = false
    }
    data class OneSimState(
        val messageText: String = "",
        val isShortCode: Boolean,
    ): ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = messageText.isNotBlank()
    }
    data class MultipleSimState(
        val messageText: String = "",
        val isShortCode: Boolean,
        val selectedSimCard: SimCardInfoDomainEntity,
    ): ChatScreenUiState() {
        override val isSendButtonEnabled: Boolean = messageText.isNotBlank()
    }
}