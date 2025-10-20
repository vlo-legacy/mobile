package com.f19.network.graphql.mappers.user

import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.model.response.ProfileBasicInfo
import com.f19.network.user.graphql.GetBasicUserInfosQuery

/**
 * Maps GetBasicUserInfos GraphQL query response to GetProfilesBasicInfoResponse
 *
 * This mapper converts the GraphQL response from the basicUserInfos query
 * to the response used throughout the app, matching the existing REST API structure.
 *
 * Note: Some fields in ProfileBasicInfo may not be available in GraphQL and will have default values.
 */
fun GetBasicUserInfosQuery.Data.toResponse(): GetProfilesBasicInfoResponse {
    val profiles = this.basicUserInfos.map { it.toProfileBasicInfo() }

    return GetProfilesBasicInfoResponse(
        data = profiles,
        code = 200,
        message = "Success",
        success = true
    )
}

/**
 * Maps Profile GraphQL type to ProfileBasicInfo
 */
fun GetBasicUserInfosQuery.BasicUserInfo.toProfileBasicInfo(): ProfileBasicInfo {
    return ProfileBasicInfo(
        id = this.id,
        userId = this.userId,
        name = this.name,
        phoneNumber = this.phoneNumber,
        verified = false, // Not in GraphQL schema
        type = "", // Not in GraphQL schema
        classification = "", // Not in GraphQL schema
        description = this.description,
        address = this.address,
        birthDate = this.birthDate?.toString(),
        website = this.website,
        email = this.email,
        companyName = this.companyName,
        avatarUrl = this.avatarURL,
        position = this.position,
        companyAddress = this.companyAddress,
        companyWebsite = this.companyWebsite,
        requestStatus = null, // Not in GraphQL schema
        givenName = null // Not in GraphQL schema
    )
}
