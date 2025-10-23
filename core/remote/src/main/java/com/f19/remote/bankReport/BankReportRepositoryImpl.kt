package com.f19.remote.bankReport

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.network.api.BankReportApi
import com.f19.network.graphql.api.BankReportGraphQLApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BankReportRepositoryImpl @Inject constructor(
    private val bankReportGraphQLApi: BankReportGraphQLApi,
    private val bankReportApi: BankReportApi,
) : BankReportRepository {
    override fun listReportedBankAccountPaginated(accountNumber: String?): Flow<PagingData<ReportedBankAccountDomainEntity>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,
            prefetchDistance = 10
        ),
        pagingSourceFactory = {
            ReportedBankAccountPagingSource(
                remoteDataSource = bankReportGraphQLApi,
                accountNumber = accountNumber,
            )
        }
    ).flow

    override suspend fun reportBankAccount(
        accountNumber: String,
        accountName: String,
        bankId: String,
        description: String,
    ) = bankReportGraphQLApi.createBankAccountBlacklist(
        accountNumber = accountNumber,
        accountName = accountName,
        bankCode = "",  // Note: bankCode is not available from REST API params
        bankId = bankId,
        countryCode = "vn"
    ).map { }

    override suspend fun getTotalReportedBankAccountCount(
        accountNumber: String,
        bankId: String,
        bankCode: String,
    ) = bankReportGraphQLApi.getBankAccountCount(
        accountNumber = accountNumber,
        bankId = bankId.takeIf { it.isNotBlank() },
        bankCode = bankCode.takeIf { it.isNotBlank() }
    )

    override fun listReportByBankIdPaginated(
        accountNumber: String,
        bankId: String,
    ) = Pager(
        config = PagingConfig(
            pageSize = 20,
            initialLoadSize = 20,
            prefetchDistance = 10
        ),
        pagingSourceFactory = {
            ReportOfBankAccountPagingSource(
                remoteDataSource = bankReportApi,
                accountNumber = accountNumber,
                bankId = bankId
            )
        }
    ).flow

    override suspend fun getReportedBankAccountDetail(
        accountNumber: String,
        bankId: String,
        bankCode: String,
    ): Resource<ReportedBankAccountDomainEntity> = bankReportGraphQLApi.getBankAccount(
        accountNumber = accountNumber
    )
}