package com.f19.search_hotline_detail.ui.state

import com.f19.model.response.HotlineInfo
import com.f19.model.response.SearchHotlineDomainEntity

data class SearchHotlineDetailState(
    val isLoading: Boolean = false,
    val hotlineInfo: SearchHotlineDomainEntity.HotlineInfoDomainEntity? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val showCallUiHandle: Boolean = false,
    val isSavingHistory: Boolean = false
)