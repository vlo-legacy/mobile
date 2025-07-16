package com.f19.model.request

data class SearchBankAccountRequest(
    val accountNumber: String,
    val page: Int = 0,
    val pageSize: Int = 10
) {
    fun toQueryMap(): Map<String, String> {
        return mapOf(
            "accountNumber" to accountNumber,
            "page" to page.toString(),
            "pageSize" to pageSize.toString()
        ).filterValues { it.isNotBlank() }
    }
} 