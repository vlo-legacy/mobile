package com.f19.phone.ui.view.component.favorite_contacts


data class ItemData(
    val title: String,
    val key: String,
    val photoUri: String,
    val contactId: String,
    val phoneNum: String,
    val isLocked: Boolean = false
)