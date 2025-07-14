package com.f19.search_screen.ui.state

data class SearchScreenState (
    val searchQuery: String = "",
    val suggestions: List<String> = listOf(
        "Tất cả",
        "Số điện thoại",
        "Tin nhắn SMS",
        "Hotline",
        "STK",
        "MST Cá Nhân",
        "MST C.Ty",
    ),
    val selectedSuggestionIdx: Int = 1
)