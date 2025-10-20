package com.f19.network.graphql.mappers.user

import com.f19.model.response.SocialMediaDataDomainEntity
import com.f19.model.response.SocialMediaDomainEntity
import com.f19.model.response.SocialMediaItemDomainEntity
import com.f19.network.user.graphql.GetSocialMediaLinksQuery

/**
 * Maps GetSocialMediaLinks GraphQL query response to SocialMediaDomainEntity
 *
 * This mapper converts the GraphQL response from the socialMediaLinks query
 * to the domain entity used throughout the app, matching the existing REST API structure.
 *
 * Note: GraphQL returns all items at once (no pagination), so we wrap them
 * in a response structure compatible with the existing domain model.
 */
fun GetSocialMediaLinksQuery.Data.toDomainEntity(): SocialMediaDomainEntity {
    val items = this.socialMediaLinks.map { it.toDomainEntity() }
    val data = SocialMediaDataDomainEntity(
        content = items,
        total = items.size,
        page = 0,
        size = items.size,
        totalPages = 1
    )

    return SocialMediaDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = data
    )
}

/**
 * Maps SocialMediaLink GraphQL type to SocialMediaItemDomainEntity
 */
fun GetSocialMediaLinksQuery.SocialMediaLink.toDomainEntity(): SocialMediaItemDomainEntity {
    return SocialMediaItemDomainEntity(
        id = this.id,
        name = this.name,
        code = this.code,
        description = this.description ?: "",
        iconUrl = this.iconURL ?: "", // Note: GraphQL uses iconURL, domain uses iconUrl
        status = this.status
    )
}
