package com.f19.chat.conversation.view.widget

import androidx.recyclerview.widget.DiffUtil
import com.f19.chat.conversation.data_class.ConversationData

class ConversationDiffCallback : DiffUtil.ItemCallback<ConversationData>() {
    override fun areItemsTheSame(oldItem: ConversationData, newItem: ConversationData): Boolean {
        return oldItem.threadId == newItem.threadId
    }

    override fun areContentsTheSame(oldItem: ConversationData, newItem: ConversationData): Boolean {
        return oldItem.threadId == newItem.threadId &&
                oldItem.phoneNumber == newItem.phoneNumber &&
                oldItem.contactName == newItem.contactName &&
                oldItem.lastMessage == newItem.lastMessage &&
                oldItem.timestamp == newItem.timestamp &&
                oldItem.unreadCount == newItem.unreadCount &&
                oldItem.isBlocked == newItem.isBlocked &&
                oldItem.isMms == newItem.isMms &&
                oldItem.isPinned == newItem.isPinned
    }
} 