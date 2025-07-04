package com.f19.general_setting.viewed_me.ui.event

import com.f19.general_setting.viewed_me.ui.state.ViewedMeTab

sealed class ViewedMeEvent {
    object Refresh : ViewedMeEvent() // Refresh both tabs
    data class ChangeTab(val tab: ViewedMeTab) : ViewedMeEvent()
    data class LoadMore(val tab: ViewedMeTab) : ViewedMeEvent() // Load more for specific tab
}