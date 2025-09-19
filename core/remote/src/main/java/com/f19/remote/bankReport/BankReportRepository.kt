package com.f19.remote.bankReport

import androidx.paging.PagingData
import com.f19.model.common.Resource
import com.f19.model.response.BlacklistBankAccountDetailDomainEntity
import com.f19.model.response.CountBankAccountReportDomainEntity
import com.f19.model.response.ReportOfBankAccountDomainEntity
import com.f19.model.response.ReportedBankAccountDomainEntity
import kotlinx.coroutines.flow.Flow

interface BankReportRepository {
    fun listReportedBankAccountPaginated(
        status: ReportedBankAccountDomainEntity.Status? = null,
        accountNumber: String? = null,
    ): Flow<PagingData<ReportedBankAccountDomainEntity>>

    suspend fun reportBankAccount(accountNumber: String, accountName: String, bankId: String, description: String): Resource<Unit>

    suspend fun getTotalReportedBankAccountCount(
        accountNumber: String,
        bankId: String,
    ): Resource<CountBankAccountReportDomainEntity>

    fun listReportByBankIdPaginated(accountNumber: String, bankId: String): Flow<PagingData<ReportOfBankAccountDomainEntity>>

    suspend fun getReportedBankAccountDetail(accountNumber: String, bankId: String): Resource<BlacklistBankAccountDetailDomainEntity>
}