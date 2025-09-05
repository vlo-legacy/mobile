package com.f19.remote.user

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.UserApi

class UserViewedMePagingSource(
    private val remoteDataSource: UserApi,
    private val type: Type = Type.VIEWED_ME,
) : PagingSource<Int, ViewerItemDomainEntity>() {
    override fun getRefreshKey(state: PagingState<Int, ViewerItemDomainEntity>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ViewerItemDomainEntity> {
        val start = params.key ?: 0

        return try {
            val response = when (type) {
                Type.VIEWED_ME -> {
                    remoteDataSource.getViewedUser(
                        page = start,
                        size = params.loadSize
                    )
                }

                Type.SEARCHED_ME -> {
                    remoteDataSource.getSearchedUser(
                        page = start,
                        pageSize = params.loadSize
                    )
                }
            }
            val data = response.data?.content?.map { it.toDomainEntity() } ?: emptyList()

            LoadResult.Page(
                data = data,
                prevKey = if (start == 0) null else start - params.loadSize,
                nextKey = if (data.isEmpty() || data.size < params.loadSize) null else start + params.loadSize
            )
        } catch (e: Exception) {
            LoadResult.Error(Exception(e))
        }
    }

    enum class Type {
        VIEWED_ME,
        SEARCHED_ME
    }
}