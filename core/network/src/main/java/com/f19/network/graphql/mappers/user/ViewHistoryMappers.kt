package com.f19.network.graphql.mappers.user

import com.f19.model.response.ViewerDataDomainEntity
import com.f19.model.response.ViewerDomainEntity
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.network.user.graphql.GetMyViewHistoryQuery

/**
 * Mappers for view history GraphQL operations
 *
 * Maps GetMyViewHistory GraphQL query response to ViewerDomainEntity
 */

/**
 * Maps GetMyViewHistory response to ViewerDomainEntity
 *
 * Note: GraphQL returns a list directly without pagination metadata,
 * so we construct the ViewerDataDomainEntity with available information.
 */
fun GetMyViewHistoryQuery.Data.toDomainEntity(page: Int, pageSize: Int): ViewerDomainEntity {
    val viewers = this.myViewHistory.map { it.toDomainEntity() }

    return ViewerDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = ViewerDataDomainEntity(
            content = viewers,
            total = viewers.size,
            page = page,
            size = pageSize,
            totalPages = if (viewers.isEmpty()) 0 else 1
        )
    )
}

/**
 * Maps ViewHistoryItem to ViewerItemDomainEntity
 */
fun GetMyViewHistoryQuery.MyViewHistory.toDomainEntity(): ViewerItemDomainEntity {
    return ViewerItemDomainEntity(
        userId = this.userId,
        phone = this.phone,
        name = this.name,
        avatarUrl = this.avatarUrl.orEmpty(),
        timestamp = this.viewedAt.toString()
    )
}
