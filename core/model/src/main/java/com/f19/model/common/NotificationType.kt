package com.f19.model.common

enum class NotificationType(val value: String) {
    VIEW_ME("VIEW_ME"),
    SEARCH_ME("SEARCH_ME"),
    REQUEST("REQUEST"),
    ACCEPT("ACCEPT"),
    REJECT("REJECT")
}

enum class NotificationStatus(val value: String) {
    ON("ON"),
    OFF("OFF")
}
