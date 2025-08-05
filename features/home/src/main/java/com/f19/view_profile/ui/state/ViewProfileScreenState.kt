package com.f19.view_profile.ui.state

import com.f19.local.model.CallLogEntry
import com.f19.model.response.DataViewProfile

data class ViewProfileScreenState(
    val dataViewProfile: DataViewProfile? = null,
    val callHistory: List<CallLogEntry> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isInContacts: Boolean = false,
    val navigationThreadId: Long? = null,
)

enum class ProfileType(val code: Int) {
    UNKNOWN(0),
    NORMAL(1),
    WARNING(2),
    SPAM(3),
    SCAM(4);

    companion object {
        /** Chuyển chuỗi (ignoreCase) → enum, mặc định UNKNOWN */
        fun from(value: String?): ProfileType =
            values().firstOrNull { it.name.equals(value ?: "", ignoreCase = true) }
                ?: UNKNOWN
    }
}
fun String?.toProfileTypeCode(): Int =
    ProfileType.from(this).code

fun DataViewProfile.typeCode(): Int =
    this.type.toProfileTypeCode()