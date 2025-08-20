package com.f19.phone.ui.mapper

import com.f19.call.model.RecentCall
import com.f19.local.entity.CallLogEntity

object CallLogEntityMapper {
    
    /**
     * Convert CallLogEntity to RecentCall with all profile fields
     */
    fun CallLogEntity.toRecentCall(): RecentCall {
        return RecentCall(
            id = this.id.toInt(),
            phoneNumber = this.phoneNumber,
            name = this.name,
            photoUri = this.photoUri,
            startTS = this.startTS,
            duration = this.duration,
            type = this.type,
            simID = this.simID,
            simColor = this.simColor,
            specificNumber = this.specificNumber,
            specificType = this.specificType,
            isUnknownNumber = this.isUnknownNumber,
            // Profile fields từ ProfileEntity
            userId = this.userId,
            verified = this.verified,
            profileType = this.profileType,
            classification = this.classification,
            description = this.description,
            address = this.address,
            birthDate = this.birthDate,
            website = this.website,
            email = this.email,
            companyName = this.companyName,
            position = this.position,
            companyAddress = this.companyAddress,
            companyWebsite = this.companyWebsite,
            groupedCalls = this.groupedCalls?.map { it.toRecentCall() }?.toMutableList()
        )
    }
    
    /**
     * Convert list of CallLogEntity to list of RecentCall
     */
    fun List<CallLogEntity>.toRecentCalls(): List<RecentCall> {
        return this.map { it.toRecentCall() }
    }
}
