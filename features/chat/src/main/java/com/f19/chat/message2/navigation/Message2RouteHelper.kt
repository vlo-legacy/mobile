package com.f19.chat.message2.navigation

import com.f19.common.constants.Destination

object Message2RouteHelper {
    
    /**
     * Tạo route để mở màn hình nhắn tin với đầy đủ tham số
     */
    fun createRoute(
        threadId: String,
        threadTitle: String? = null,
        threadText: String? = null,
        threadNumber: String? = null,
        searchedMessageId: Long? = null,
        isRecycleBin: Boolean = false,
        isLaunchedFromShortcut: Boolean = false
    ): String {
        val baseRoute = "message2/$threadId"
        
        val params = mutableListOf<String>()
        
        threadTitle?.let { params.add("threadTitle=$it") }
        threadText?.let { params.add("threadText=$it") }
        threadNumber?.let { params.add("threadNumber=$it") }
        searchedMessageId?.let { params.add("searchedMessageId=$it") }
        if (isRecycleBin) params.add("isRecycleBin=true")
        if (isLaunchedFromShortcut) params.add("isLaunchedFromShortcut=true")
        
        return if (params.isNotEmpty()) {
            "$baseRoute?${params.joinToString("&")}"
        } else {
            baseRoute
        }
    }
    
    /**
     * Tạo route đơn giản chỉ với threadId
     */
    fun createSimpleRoute(threadId: String): String {
        return "message2/$threadId"
    }
    
    /**
     * Tạo route đơn giản chỉ với threadId (Long)
     */
    fun createSimpleRoute(threadId: Long): String {
        return createSimpleRoute(threadId.toString())
    }
    
    /**
     * Tạo route từ threadId (tương thích với cách cũ)
     */
    fun createRouteFromThreadId(threadId: Long): String {
        return createSimpleRoute(threadId)
    }
    
    /**
     * Tạo route từ conversation object (tương tự project cũ)
     */
    fun createRouteFromConversation(
        threadId: Long,
        title: String? = null,
        isRecycleBin: Boolean = false
    ): String {
        return createRoute(
            threadId = threadId.toString(),
            threadTitle = title,
            isRecycleBin = isRecycleBin
        )
    }
    
    /**
     * Tạo route cho cuộc hội thoại mới
     */
    fun createRouteForNewConversation(
        phoneNumber: String,
        name: String? = null,
        initialText: String? = null
    ): String {
        return createRoute(
            threadId = phoneNumber, // Sử dụng phoneNumber làm threadId tạm thời
            threadTitle = name,
            threadText = initialText,
            threadNumber = phoneNumber
        )
    }
    
    /**
     * Tạo route cho cuộc hội thoại mới (chỉ với phoneNumber)
     */
    fun createRouteForNewConversation(phoneNumber: String): String {
        return createRoute(
            threadId = phoneNumber,
            threadNumber = phoneNumber
        )
    }
}
