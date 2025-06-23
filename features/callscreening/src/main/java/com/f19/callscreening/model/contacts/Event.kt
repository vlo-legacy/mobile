package com.f19.callscreening.model.contacts

import kotlinx.serialization.Serializable

@Serializable
data class Event(var value: String, var type: Int)