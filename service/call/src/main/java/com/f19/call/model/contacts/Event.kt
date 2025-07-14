package com.f19.call.model.contacts

import kotlinx.serialization.Serializable

@Serializable
data class Event(var value: String, var type: Int)