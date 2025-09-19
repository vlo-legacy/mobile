package com.f19.remote.bankReport

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.ReportOfBankAccountDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.BankReportApi

class ReportOfBankAccountPagingSource(
    private val remoteDataSource: BankReportApi,
    private val accountNumber: String,
    private val bankId: String,
) : PagingSource<Int, ReportOfBankAccountDomainEntity>() {
    override fun getRefreshKey(state: PagingState<Int, ReportOfBankAccountDomainEntity>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ReportOfBankAccountDomainEntity> {
        val start = params.key ?: 0
        val size = params.loadSize

        val response = remoteDataSource.listReportByBankIdPaginated(
            accountNumber = accountNumber,
            bankId = bankId,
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
            LoadResult.Error(Exception(response.errorOrNull))
        }
    }
}