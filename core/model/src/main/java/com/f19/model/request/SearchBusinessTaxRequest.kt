package com.f19.model.request

data class SearchBusinessTaxRequest(
    val keySearch: String,
    val page: Int = 0,
    val size: Int = 20
) {
    fun toQueryMap(): Map<String, String> {
        return mapOf(
            "keySearch" to keySearch,
            "page" to page.toString(),
            "size" to size.toString()
        ).filterValues { it.isNotBlank() }
    }
} 