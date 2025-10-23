package com.f19.remote.bankReport

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.f19.model.common.Resource
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.network.graphql.api.BankReportGraphQLApi

class ReportedBankAccountPagingSource(
    private val remoteDataSource: BankReportGraphQLApi,
    private val accountNumber: String? = null,
) : PagingSource<Int, ReportedBankAccountDomainEntity>() {
    override fun getRefreshKey(state: PagingState<Int, ReportedBankAccountDomainEntity>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ReportedBankAccountDomainEntity> {
        val start = params.key ?: 0
        val size = params.loadSize

        val response = remoteDataSource.getBankAccounts(
            limit = size,
            bankId = null,
            countryCode = null,
            typeEnum = null,
            page = start
        )

        return if (response is Resource.Success) {
            LoadResult.Page(
                data = response.data,
                prevKey = if (start == 0) null else start - 1,
                nextKey = if (response.data.isEmpty()) null else start + 1
            )
        } else {
            LoadResult.Error(Exception(response.errorOrNull))
        }
    }
}