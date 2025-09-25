package com.f19.local.model

import com.f19.model.response.ViewProfileDomainEntity

fun ViewProfileDomainEntity.toProfileEntity(phoneNumber: String): ProfileEntity {
    return ProfileEntity(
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
        updatedAt = System.currentTimeMillis(),
        givenName = this.givenName
    )
}

fun ProfileEntity.toDomainEntity(): ViewProfileDomainEntity {
    return ViewProfileDomainEntity(
        id = this.id?:"",
        userId = this.userId?:"",
        name = this.name?:"",
        phoneNumber = this.phoneNumber,
        verified = this.verified?:false,
        type = this.type?:"",
        classification = this.classification?:"",
        description = this.description?:"",
        address = this.address?:"",
        birthDate = this.birthDate?:"",
        website = this.website?:"",
        email = this.email?:"",
        companyName = this.companyName?:"",
        avatarUrl = this.avatarUrl?:"",
        position = this.position?:"",
        companyAddress = this.companyAddress?:"",
        companyWebsite = this.companyWebsite?:"",
        givenName=this.givenName?:"",
    )
}

