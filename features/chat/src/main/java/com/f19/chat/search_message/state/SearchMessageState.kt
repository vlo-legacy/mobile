package com.f19.chat.search_message.state

data class SearchMessageState(
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val searchResults: List<MessageSearchResult> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false
)

data class MessageSearchResult(
    val messageId: String,
    val messageBody: String,
    val phoneNumber: String,
    val contactName: String?,
    val timestamp: Long,
    val threadId: Long,
    val isSent: Boolean,
    val searchMatchType: SearchMatchType = SearchMatchType.MESSAGE_CONTENT
)

// Enum để xác định loại kết quả tìm kiếm
enum class SearchMatchType {
    MESSAGE_CONTENT,  // Tìm thấy trong nội dung tin nhắn
    CONTACT_NAME,     // Tìm thấy theo tên liên hệ
    PHONE_NUMBER      // Tìm thấy theo số điện thoại
}