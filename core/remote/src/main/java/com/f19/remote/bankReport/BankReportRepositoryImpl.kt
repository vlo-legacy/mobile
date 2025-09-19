package com.f19.remote.bankReport

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.ReportBankAccountRequestDTO
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.BankReportApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BankReportRepositoryImpl @Inject constructor(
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
                remoteDataSource = bankReportApi,
                accountNumber = accountNumber,
            )
        }
    ).flow

    override suspend fun reportBankAccount(
        accountNumber: String,
        accountName: String,
        bankId: String,
        description: String,
    ) = bankReportApi.reportBankAccount(
        ReportBankAccountRequestDTO(
            accountNumber = accountNumber,
            accountName = accountName,
            bankId = bankId,
            description = description,
            countryCode = "vn"
        )
    )

    override suspend fun getTotalReportedBankAccountCount(
        accountNumber: String,
        bankId: String,
        bankCode: String,
    ) = bankReportApi.getTotalReportedBankAccountCount(
        accountNumber = accountNumber,
        bankId = bankId.takeIf { it.isNotBlank() },
        bankCode = bankCode.takeIf { it.isNotBlank() }
    ).map { it.toDomainEntity() }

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
    ): Resource<ReportedBankAccountDomainEntity> = bankReportApi.getReportedBankAccountDetail(
        accountNumber = accountNumber,
        bankId = bankId.takeIf { it.isNotBlank() },
        bankCode = bankCode.takeIf { it.isNotBlank() }
    ).map { it.toDomainEntity() }
}