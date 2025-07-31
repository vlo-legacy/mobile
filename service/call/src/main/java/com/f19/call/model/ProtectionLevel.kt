package com.f19.call.model

enum class ProtectionLevel(val value: String) {
    OFF("OFF"),
    BASIC("BASIC"),
    MAXIMUM("MAXIMUM");

    override fun toString(): String = value

    companion object {
        fun fromValue(value: String): ProtectionLevel? {
            return values().find { it.value == value }
        }
    }
}
