package com.f19.general_setting.viewed_me.ui.state

import com.f19.model.response.SocialMediaItem
import com.f19.model.response.Viewer
import com.f19.model.response.ViewerResponse
import com.f19.network.api.UserProfile


data class ViewedMeState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTab: ViewedMeTab = ViewedMeTab.VIEWED,
    val successMessage: String? = null,
    val viewer: ViewerResponse? = null, // Danh sách người đã xem
    val search: ViewerResponse? = null // Danh sách người đã tìm kiếm
)
enum class ViewedMeTab {
    VIEWED, // "Đã xem tôi"
    SEARCHED // "Đã tìm kiếm tôi"
}