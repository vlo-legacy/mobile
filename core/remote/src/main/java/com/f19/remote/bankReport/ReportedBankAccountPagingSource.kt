package com.f19.remote.bankReport

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.BankReportApi

class ReportedBankAccountPagingSource(
    private val remoteDataSource: BankReportApi,
    private val status: ReportedBankAccountDomainEntity.Status?,
    private val accountNumber: String? = null,
) : PagingSource<Int, ReportedBankAccountDomainEntity>() {
    override fun getRefreshKey(state: PagingState<Int, ReportedBankAccountDomainEntity>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ReportedBankAccountDomainEntity> {
        val start = params.key ?: 0
        val size = params.loadSize

        val response = remoteDataSource.listReportedBankAccountPaginated(
            accountNumber = accountNumber.takeIf { it.isNullOrBlank().not() },
            status = status?.value,
            page = start,
            size = size
        ).map { it.toDomainEntity() }

        return if (response is Resource.Success) {
            LoadResult.Page(
                data = response.data.content,
                prevKey = if (start == 0) null else start - 1,
                nextKey = if (response.data.content.isEmpty()) null else start + 1
            )
        } else {
            LoadResult.Error(Exception(response.error))
        }
    }
}