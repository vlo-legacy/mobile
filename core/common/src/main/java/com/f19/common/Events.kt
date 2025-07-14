package com.f19.common

object Events {
    class RefreshConversations

    data class MarkMessageAsRead(val threadId: Long, val sender: String)
}