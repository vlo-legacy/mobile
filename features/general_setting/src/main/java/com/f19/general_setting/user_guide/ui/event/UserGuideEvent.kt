package com.f19.general_setting.user_guide.ui.event

sealed class UserGuideEvent {
    object LoadUserGuide : UserGuideEvent()
    object ClearError : UserGuideEvent()
} 