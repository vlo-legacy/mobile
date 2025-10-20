package com.f19.model.request

/**
 * Dùng cho API search phone numbers (query truyền qua @QueryMap)
 */
data class SearchPhoneNumberRequest(
    val name: String? = null,
    val phoneNumber: String? = null,
    val searchType: String = "manual",
    val page: Int = 1,
    val pageSize: Int = 10
) {
    fun toQueryMap(): Map<String, String> = buildMap {
        name?.let { put("name", it) }
        phoneNumber?.let { put("phoneNumber", it) }
        put("searchType", searchType)
        put("page", page.toString())
        put("pageSize", pageSize.toString())
    }
}

