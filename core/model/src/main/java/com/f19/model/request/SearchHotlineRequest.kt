package com.f19.model.request

/**
 * Dùng cho API search hotlines (query truyền qua @QueryMap)
 */
data class SearchHotlineRequest(
    val name: String? = null,
    val phoneNumber: String? = null,
    val page: Int = 1,
    val pageSize: Int = 10
) {
    fun toQueryMap(): Map<String, String> = buildMap {
        name?.let { put("name", it) }
        phoneNumber?.let { put("phoneNumber", it) }
        put("page", page.toString())
        put("pageSize", pageSize.toString())
    }
}
