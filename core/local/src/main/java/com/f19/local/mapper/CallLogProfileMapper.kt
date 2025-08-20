package com.f19.local.mapper

import com.f19.local.entity.CallLogEntity
import com.f19.local.model.ProfileEntity

object CallLogProfileMapper {
    
    /**
     * Cập nhật CallLogEntity với thông tin từ ProfileEntity
     * Chỉ update những trường có giá trị trong ProfileEntity
     */
    fun updateCallLogWithProfile(callLog: CallLogEntity, profile: ProfileEntity): CallLogEntity {
        return callLog.copy(
            // Thông tin cơ bản
            name = profile.name ?: callLog.name,
            photoUri = profile.avatarUrl ?: callLog.photoUri,
            
            // Thông tin từ ProfileEntity
            userId = profile.userId ?: callLog.userId,
            verified = profile.verified ?: callLog.verified,
            profileType = profile.type ?: callLog.profileType,
            classification = profile.classification ?: callLog.classification,
            description = profile.description ?: callLog.description,
            address = profile.address ?: callLog.address,
            birthDate = profile.birthDate ?: callLog.birthDate,
            website = profile.website ?: callLog.website,
            email = profile.email ?: callLog.email,
            companyName = profile.companyName ?: callLog.companyName,
            position = profile.position ?: callLog.position,
            companyAddress = profile.companyAddress ?: callLog.companyAddress,
            companyWebsite = profile.companyWebsite ?: callLog.companyWebsite
        )
    }
    
    /**
     * Kiểm tra xem CallLog có cần update từ Profile không
     */
    fun shouldUpdateCallLog(callLog: CallLogEntity, profile: ProfileEntity): Boolean {
        return callLog.userId != profile.userId ||
                callLog.name != profile.name ||
                callLog.photoUri != profile.avatarUrl ||
                callLog.verified != profile.verified ||
                callLog.profileType != profile.type ||
                callLog.classification != profile.classification ||
                callLog.description != profile.description ||
                callLog.address != profile.address ||
                callLog.birthDate != profile.birthDate ||
                callLog.website != profile.website ||
                callLog.email != profile.email ||
                callLog.companyName != profile.companyName ||
                callLog.position != profile.position ||
                callLog.companyAddress != profile.companyAddress ||
                callLog.companyWebsite != profile.companyWebsite
    }
}
