package com.f19.model.request

class UpdateBlockSettingRequest(
    val protectionLevel: String? = null,
    val blockNonContacts: Boolean? = false,
    val blockForeignNumbers: Boolean? = false,
    val blockUnknownNumbers: Boolean? = false
)