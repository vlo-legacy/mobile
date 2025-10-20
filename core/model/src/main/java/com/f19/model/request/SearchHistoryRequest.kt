package com.f19.model.request

/**
 * Dùng cho API search histories (query truyền qua @QueryMap)
 */
data class SearchHistoryRequest(
    val entityType: String = "profile",
    val page: Int = 1,
    val pageSize: Int = 10
) {
    fun toQueryMap(): Map<String, String> = buildMap {
        put("entityType", entityType)
        put("page", page.toString())
        put("pageSize", pageSize.toString())
    }
} 