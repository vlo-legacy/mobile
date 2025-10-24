package com.f19.network.graphql.mappers.search

import com.f19.model.response.ViewerDataDomainEntity
import com.f19.model.response.ViewerDomainEntity
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.network.info.graphql.MySearchersQuery

/**
 * Maps MySearchersQuery response to ViewerDomainEntity
 * Updated for new GraphQL schema with simplified UserSearch type
 */
internal fun MySearchersQuery.Data.toDomainEntity(): ViewerDomainEntity {
    val viewers = this.mySearchers?.data?.mapNotNull { userSearch ->
        userSearch?.let {
            ViewerItemDomainEntity(
                userId = it.userId,
                phone = it.phone ?: "",
                name = it.name ?: "",
                avatarUrl = it.avatarUrl ?: "",
                timestamp = it.searchedAt?.toString() ?: ""
            )
        }
    }.orEmpty()

    return ViewerDomainEntity(
        code = 200,
        message = "Success",
        success = true,
        data = ViewerDataDomainEntity(
            content = viewers,
            total = this.mySearchers?.total ?: 0,
            page = this.mySearchers?.page ?: 0,
            size = this.mySearchers?.size ?: 0,
            totalPages = this.mySearchers?.totalPages ?: 0
        )
    )
}
