package com.f19.call.model

import android.telephony.PhoneNumberUtils
import com.f19.call.extensions.normalizePhoneNumber
import com.f19.call.extensions.toDayCode

@kotlinx.serialization.Serializable
data class RecentCall(
    val id: Long,
    val phoneNumber: String,
    val name: String,
    val photoUri: String,
    val startTS: Long,
    val duration: Int,
    val type: Int,
    val simID: Int,
    val simColor: Int,
    val specificNumber: String,
    val specificType: String,
    val isUnknownNumber: Boolean,
    val groupedCalls: MutableList<RecentCall>? = null,
    val contactId: String? = null,
    
    // Thêm các trường từ ProfileEntity
    val userId: String? = null,
    val verified: Boolean? = null,
    val profileType: String? = null,
    val classification: String? = null,
    val description: String? = null,
    val address: String? = null,
    val birthDate: String? = null,
    val website: String? = null,
    val email: String? = null,
    val companyName: String? = null,
    val position: String? = null,
    val companyAddress: String? = null,
    val companyWebsite: String? = null,
    val profileUri: String? = null,
) : CallLogItem() {
    fun doesContainPhoneNumber(text: String): Boolean {
        return if (text.toIntOrNull() != null) {
            val normalizedText = text.normalizePhoneNumber()
            PhoneNumberUtils.compare(phoneNumber.normalizePhoneNumber(), normalizedText) ||
                    phoneNumber.contains(text) ||
                    phoneNumber.normalizePhoneNumber().contains(normalizedText) ||
                    phoneNumber.contains(normalizedText)
        } else {
            false
        }
    }

    fun getDayCode() = startTS.toDayCode()
}