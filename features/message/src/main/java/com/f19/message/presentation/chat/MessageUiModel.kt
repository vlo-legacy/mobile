package com.f19.message.presentation.chat

import com.f19.message.domain.entity.MessageDetailEntity

sealed class MessageUiModel {
    data class MessageItem(
        val messageEntity: MessageDetailEntity,
        val simType: SIMType = SIMType.NONE,
    ) : MessageUiModel() {
        enum class SIMType {
            NONE, SIM1, SIM2
        }
    }

    data class DateSeparator(val timeInMillis: Long) : MessageUiModel()
}