package com.f19.chat.conversation.session

object ConversationSession {
    var isAuthenticatedInSession: Boolean = false
        private set

    fun setAuthenticated(authenticated: Boolean) {
        isAuthenticatedInSession = authenticated
    }

    fun reset() {
        isAuthenticatedInSession = false
    }
}