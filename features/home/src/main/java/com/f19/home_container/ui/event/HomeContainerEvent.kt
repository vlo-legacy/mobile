package com.f19.home_container.ui.event

sealed class UIEvent {
    object RequestPermissions : UIEvent()
    object RequestMandatoryPermissions : UIEvent()
    object OpenSettings : UIEvent()
}