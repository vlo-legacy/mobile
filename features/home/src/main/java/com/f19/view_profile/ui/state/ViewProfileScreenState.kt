package com.f19.view_profile.ui.state

import com.f19.call.model.ContactInfo
import com.f19.local.model.CallLogEntry
import com.f19.model.SIMInfo
import com.f19.model.response.ViewProfileDomainEntity

data class ViewProfileScreenState(
    val dataViewProfile: ViewProfileDomainEntity = ViewProfileDomainEntity(),
    val callHistory: List<CallLogEntry> = emptyList(),
    val isLoading: Boolean = false,
    val success: String? = null,
    val error: String? = null,
    val isInContacts: Boolean = false,
    val isFavourite: Boolean = false,
    val isBlock: Boolean = false,
    val navigationThreadId: Long? = null,
    val showSelectSim: Boolean? = false,
    val startCall: Boolean? = false,
    val showCallUiHandle: Boolean = false,
    val simAccounts: List<SIMInfo> = emptyList(),
    val reportCount: Int = 0,
    val dataInContact:ContactInfo?=null,
    val userHaveReported: Boolean = false,
    val hasRemovedSpam: Boolean = false
)

enum class ProfileType(val code: Int) {
    UNKNOWN(0),
    NORMAL(1),
    WARNING(2),
    SPAM(3),
    SCAM(4),
    ADVERTISING(5);

    companion object {
        /** Chuyển chuỗi (ignoreCase) → enum, mặc định UNKNOWN */
        fun from(value: String?): ProfileType =
            entries.firstOrNull { it.name.equals(value ?: "", ignoreCase = true) }
                ?: UNKNOWN
    }
}
fun String?.toProfileTypeCode(): Int =
    ProfileType.from(this).code

fun ViewProfileDomainEntity.typeCode(): Int =
    this.classification.toProfileTypeCode()