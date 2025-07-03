package com.f19.general_setting.viewed_me.ui.event

import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab

sealed class ViewedMeEvent {
    object RefreshViewedUsers : ViewedMeEvent()
    data class ChangeTab(val tab: ViewedMeTab) : ViewedMeEvent()
}