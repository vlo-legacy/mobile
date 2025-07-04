package com.f19.general_setting.viewed_me.ui.state

import com.f19.model.response.SocialMediaItem
import com.f19.model.response.Viewer
import com.f19.model.response.ViewerResponse
import com.f19.network.api.UserProfile


data class ViewedMeState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false, // Track load more state
    val error: String? = null,
    val selectedTab: ViewedMeTab = ViewedMeTab.VIEWED,
    val successMessage: String? = null,
    val viewer: ViewerResponse? = null,
    val search: ViewerResponse? = null,
    val viewerPage: Int = 0, // Current page for viewed users
    val searchPage: Int = 0, // Current page for searched users
    val hasMoreViewers: Boolean = true, // Whether more viewed users are available
    val hasMoreSearched: Boolean = true // Whether more searched users are available
)

enum class ViewedMeTab {
    VIEWED, // "Đã xem tôi"
    SEARCHED // "Đã tìm kiếm tôi"
}