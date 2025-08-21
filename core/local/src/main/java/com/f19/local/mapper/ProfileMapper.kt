package com.f19.local.mapper

import com.f19.local.model.ProfileEntity
import com.f19.model.response.DataViewProfile
import com.f19.model.response.ViewProfileResponse

object ProfileMapper {
    
    fun ViewProfileResponse.toProfileEntity(): ProfileEntity {
        return ProfileEntity(
            phoneNumber = data.phoneNumber, // Primary key
            id = data.id,                   // Có thể null
            userId = data.userId,
            name = data.name,
            verified = data.verified,
            type = data.type,
            classification = data.classification,
            description = data.description,
            address = data.address,
            birthDate = data.birthDate,
            website = data.website,
            email = data.email,
            companyName = data.companyName,
            avatarUrl = data.avatarUrl,
            position = data.position,
            companyAddress = data.companyAddress,
            companyWebsite = data.companyWebsite
        )
    }
    
    fun DataViewProfile.toProfileEntity(): ProfileEntity {
        return ProfileEntity(
            phoneNumber = phoneNumber,      // Primary key
            id = id,                        // Có thể null
            userId = userId,
            name = name,
            verified = verified,
            type = type,
            classification = classification,
            description = description,
            address = address,
            birthDate = birthDate,
            website = website,
            email = email,
            companyName = companyName,
            avatarUrl = avatarUrl,
            position = position,
            companyAddress = companyAddress,
            companyWebsite = companyWebsite
        )
    }
}