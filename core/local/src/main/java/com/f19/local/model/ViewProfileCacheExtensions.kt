package com.f19.local.model

import com.f19.model.response.ViewProfileDomainEntity

fun ViewProfileDomainEntity.toCacheEntity(phoneNumber: String): ViewProfileCacheEntity {
    return ViewProfileCacheEntity(
        phoneNumber = phoneNumber,
        id = this.id,
        userId = this.userId,
        name = this.name,
        verified = this.verified,
        type = this.type,
        classification = this.classification,
        description = this.description,
        address = this.address,
        birthDate = this.birthDate,
        website = this.website,
        email = this.email,
        companyName = this.companyName,
        avatarUrl = this.avatarUrl,
        position = this.position,
        companyAddress = this.companyAddress,
        companyWebsite = this.companyWebsite,
        userHaveReported = null, // Will be updated later by getMyPhoneReportUseCase
        createdAt = System.currentTimeMillis(),
        updatedAt = System.currentTimeMillis()
    )
}

fun ViewProfileCacheEntity.toDomainEntity(): ViewProfileDomainEntity {
    return ViewProfileDomainEntity(
        id = this.id,
        userId = this.userId,
        name = this.name,
        phoneNumber = this.phoneNumber,
        verified = this.verified,
        type = this.type,
        classification = this.classification,
        description = this.description,
        address = this.address,
        birthDate = this.birthDate,
        website = this.website,
        email = this.email,
        companyName = this.companyName,
        avatarUrl = this.avatarUrl,
        position = this.position,
        companyAddress = this.companyAddress,
        companyWebsite = this.companyWebsite
    )
}
