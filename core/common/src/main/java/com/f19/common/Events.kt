package com.f19.common

object Events {
    class RefreshConversations
    
    class RefreshMessages

    data class MarkMessageAsRead(val threadId: Long, val sender: String)
}