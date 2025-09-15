package com.f19.message.data.local.pagingsource

import androidx.compose.ui.util.fastFilter
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.f19.message.data.local.datasource.BlockPhoneNumberLocalDataSource
import com.f19.message.data.local.datasource.MessageLocalDataSource
import com.f19.message.domain.entity.ConversationFilterCriteria
import com.f19.model.message.ConversationDomainEntity
import kotlinx.coroutines.CancellationException

class ConversationPagingSource(
    private val localDataSource: MessageLocalDataSource,
    private val blockPhoneNumberLocalDataSource: BlockPhoneNumberLocalDataSource,
    private val filterCriteria: ConversationFilterCriteria? = null,
    private val query: String? = null,
) : PagingSource<Int, ConversationDomainEntity>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ConversationDomainEntity> {
        val page = params.key ?: 0
        val pageSize = params.loadSize

        return try {
            val blockedNumber = filterCriteria?.let {
                blockPhoneNumberLocalDataSource.getBlockedPhoneNumbers()
            } ?: emptySet()

            if (query?.isBlank() == true) return LoadResult.Page(
                data = emptyList(),
                prevKey = null,
                nextKey = null
            )

            val conversations = localDataSource.getConversationsPaginated(
                pageSize = pageSize,
                offset = page * pageSize,
                filterCriteria = filterCriteria,
                query = query,
            ).fastFilter {
                when (filterCriteria) {
                    null -> true
                    ConversationFilterCriteria.BLOCKED -> blockedNumber.contains(it.address)
                    else -> blockedNumber.contains(it.address).not()
                }
            }

            LoadResult.Page(
                data = conversations,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (conversations.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            when (e) {
                is CancellationException -> throw e
                is SecurityException -> LoadResult.Error(SecurityException("SMS permission required", e))
                else -> LoadResult.Error(e)
            }
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ConversationDomainEntity>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
}