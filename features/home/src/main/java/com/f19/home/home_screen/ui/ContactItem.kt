package com.f19.home.home_screen.ui

import java.util.Date

data class ContactItem(
    val id: String,
    val name: String,
    val phone: String,
    val lastCall: Date? = null,
    val isBlocked: Boolean = false,
    val isFavorite: Boolean = false
)