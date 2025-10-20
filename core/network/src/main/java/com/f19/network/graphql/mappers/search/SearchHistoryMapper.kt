package com.f19.network.graphql.mappers.search

import com.f19.model.response.ViewerDataDomainEntity
import com.f19.model.response.ViewerDomainEntity
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.network.search.graphql.GetMySearchersQuery

/**
 * Maps GetMySearchersQuery response to ViewerDomainEntity
 */
internal fun GetMySearchersQuery.Data.toDomainEntity(): ViewerDomainEntity {
    val viewers = this.mySearchers.data.map { userSearch ->
        ViewerItemDomainEntity(
            userId = userSearch.searcherUserId,
            phone = "",
            name = "",
            avatarUrl = "",
            timestamp = userSearch.createdAt
        )
    }

    return ViewerDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = ViewerDataDomainEntity(
            content = viewers,
            total = this.mySearchers.total,
            page = this.mySearchers.page,
            size = this.mySearchers.size,
            totalPages = this.mySearchers.totalPages
        )
    )
}
