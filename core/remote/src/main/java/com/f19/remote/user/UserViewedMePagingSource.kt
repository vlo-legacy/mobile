package com.f19.remote.user

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.f19.model.common.Resource
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.network.graphql.api.SearchGraphQLApi
import com.f19.network.graphql.api.UserGraphQLApi

class UserViewedMePagingSource(
    private val userGraphQLApi: UserGraphQLApi,
    private val searchGraphQLApi: SearchGraphQLApi,
    private val type: Type = Type.VIEWED_ME,
) : PagingSource<Int, ViewerItemDomainEntity>() {
    override fun getRefreshKey(state: PagingState<Int, ViewerItemDomainEntity>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ViewerItemDomainEntity> {
        val start = params.key ?: 1

        return try {
            val resource = when (type) {
                Type.VIEWED_ME -> {
                    userGraphQLApi.getMyViewHistory(
                        page = start,
                        size = params.loadSize
                    )
                }

                Type.SEARCHED_ME -> {
                    searchGraphQLApi.getMySearchers(
                        page = start,
                        pageSize = params.loadSize
                    )
                }
            }

            when (resource) {
                is Resource.Success -> {
                    val data = resource.data.data.content

                    LoadResult.Page(
                        data = data,
                        prevKey = if (start == 1) null else start - params.loadSize,
                        nextKey = if (data.isEmpty() || data.size < params.loadSize) null else start + params.loadSize
                    )
                }
                is Resource.Error -> {
                    LoadResult.Error(resource.error)
                }
                else -> {
                    LoadResult.Error(Exception("Unexpected resource state"))
                }
            }
        } catch (e: Exception) {
            LoadResult.Error(Exception(e))
        }
    }

    enum class Type {
        VIEWED_ME,
        SEARCHED_ME
    }
}