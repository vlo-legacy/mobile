package com.f19.search_hotline_detail.ui.state

import com.f19.model.response.HotlineInfo

data class SearchHotlineDetailState(
    val isLoading: Boolean = false,
    val hotlineInfo: HotlineInfo? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSavingHistory: Boolean = false
)