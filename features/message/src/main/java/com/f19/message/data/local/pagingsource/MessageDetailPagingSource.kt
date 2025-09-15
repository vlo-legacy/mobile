package com.f19.message.data.local.pagingsource

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.f19.message.data.local.datasource.MessageLocalDataSource
import com.f19.message.domain.entity.MessageDetailEntity
import kotlinx.coroutines.CancellationException

class MessageDetailPagingSource(
    private val localDataSource: MessageLocalDataSource,
    private val threadId: Long
) : PagingSource<Int, MessageDetailEntity>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MessageDetailEntity> {
        val page = params.key ?: 0
        val pageSize = params.loadSize

        return try {
            val messages = localDataSource.getMessagesByThreadId(
                threadId = threadId,
                pageSize = pageSize,
                offset = page * pageSize
            )

            LoadResult.Page(
                data = messages,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (messages.isEmpty() || messages.size < pageSize) null else page + 1
            )
        } catch (e: Exception) {
            when (e) {
                is CancellationException -> throw e
                is SecurityException -> LoadResult.Error(SecurityException("SMS permission required", e))
                else -> LoadResult.Error(e)
            }
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MessageDetailEntity>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
}