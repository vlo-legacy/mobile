package com.f19.general_setting.viewed_me.ui.state

import com.f19.model.response.SocialMediaItem
import com.f19.model.response.Viewer
import com.f19.network.api.UserProfile


data class ViewedMeState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val users: List<Viewer> = emptyList() // Danh sách người đã xem
)