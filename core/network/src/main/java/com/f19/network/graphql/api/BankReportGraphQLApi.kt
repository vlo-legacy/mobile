package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.CountBankAccountReportDomainEntity
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.info.toDomainEntity
import com.f19.network.graphql.mappers.info.toDomainEntityList
import com.f19.network.info.graphql.CreateBankAccountBlacklistMutation
import com.f19.network.info.graphql.GetBankAccountCountQuery
import com.f19.network.info.graphql.GetBankAccountQuery
import com.f19.network.info.graphql.GetBankAccountReportsQuery
import com.f19.network.info.graphql.GetBankAccountsQuery
import com.f19.network.info.graphql.type.BankAccountCreateInput
import javax.inject.Inject
import javax.inject.Singleton
import com.f19.network.BuildConfig as NetworkBuildConfig

/**
 * GraphQL API for Bank Report Service
 *
 * Handles bank account reporting and blacklist operations.
 * Uses Info Service GraphQL endpoint as bank reports are part of the info schema.
 *
 * **Replaces:** BankReportApi (REST)
 */
@Singleton
class BankReportGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}/info/graphql")
        .build()

    /**
     * Get bank account details by account number
     *
     * **GraphQL equivalent of:** `BankReportApi.getReportedBankAccountDetail()`
     *
     * @param accountNumber Bank account number to query
     * @return Resource<ReportedBankAccountDomainEntity> containing bank account details
     */
    suspend fun getBankAccount(accountNumber: String): Resource<ReportedBankAccountDomainEntity> {
        return apolloClient
            .query(GetBankAccountQuery(accountNumber))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Get count of reports for a bank account
     *
     * **GraphQL equivalent of:** `BankReportApi.getTotalReportedBankAccountCount()`
     *
     * @param accountNumber Bank account number
     * @param bankId Optional bank ID filter
     * @param bankCode Optional bank code filter
     * @return Resource<CountBankAccountReportDomainEntity> containing report count
     */
    suspend fun getBankAccountCount(
        accountNumber: String,
        bankId: String?,
        bankCode: String?
    ): Resource<CountBankAccountReportDomainEntity> {
        return apolloClient
            .query(
                GetBankAccountCountQuery(
                    accountNumber = accountNumber,
                    bankId = Optional.presentIfNotNull(bankId),
                    bankCode = Optional.presentIfNotNull(bankCode)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Get paginated list of bank account reports
     *
     * **GraphQL equivalent of:** `BankReportApi.listReportByBankIdPaginated()`
     *
     * @param accountNumber Bank account number
     * @param bankId Optional bank ID filter
     * @param bankCode Optional bank code filter
     * @param page Page number (0-indexed)
     * @param limit Items per page
     * @return Resource<List<ReportedBankAccountDomainEntity>> containing list of reports
     */
    suspend fun getBankAccountReports(
        accountNumber: String,
        bankId: String?,
        bankCode: String?,
        page: Int?,
        limit: Int?
    ): Resource<List<ReportedBankAccountDomainEntity>> {
        return apolloClient
            .query(
                GetBankAccountReportsQuery(
                    accountNumber = accountNumber,
                    bankId = Optional.presentIfNotNull(bankId),
                    bankCode = Optional.presentIfNotNull(bankCode),
                    page = Optional.presentIfNotNull(page),
                    limit = Optional.presentIfNotNull(limit)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntityList() }
    }

    /**
     * Get paginated list of bank accounts with filters
     *
     * **GraphQL equivalent of:** `BankReportApi.listReportedBankAccountPaginated()`
     *
     * @param limit Items per page
     * @param bankId Optional bank ID filter
     * @param countryCode Optional country code filter
     * @param typeEnum Optional type filter
     * @param page Page number (0-indexed)
     * @return Resource<List<ReportedBankAccountDomainEntity>> containing list of bank accounts
     */
    suspend fun getBankAccounts(
        limit: Int?,
        bankId: String?,
        countryCode: String?,
        typeEnum: String?,
        page: Int?
    ): Resource<List<ReportedBankAccountDomainEntity>> {
        return apolloClient
            .query(
                GetBankAccountsQuery(
                    limit = Optional.presentIfNotNull(limit),
                    bankId = Optional.presentIfNotNull(bankId),
                    countryCode = Optional.presentIfNotNull(countryCode),
                    typeEnum = Optional.presentIfNotNull(typeEnum),
                    page = Optional.presentIfNotNull(page)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntityList() }
    }

    /**
     * Report a bank account (create blacklist entry)
     *
     * **GraphQL equivalent of:** `BankReportApi.reportBankAccount()`
     *
     * @param accountNumber Bank account number
     * @param accountName Account holder name
     * @param bankCode Bank code
     * @param bankId Bank ID
     * @param countryCode Country code
     * @param classification Optional classification (spam level)
     * @param typeEnum Optional type enum
     * @param spamScore Optional spam score
     * @param verified Optional verification status
     * @return Resource<ReportedBankAccountDomainEntity> containing the created report
     */
    suspend fun createBankAccountBlacklist(
        accountNumber: String,
        accountName: String,
        bankCode: String,
        bankId: String,
        countryCode: String,
        classification: Int? = null,
        typeEnum: Int? = null,
        spamScore: Double? = null,
        verified: Boolean? = null
    ): Resource<ReportedBankAccountDomainEntity> {
        val input = BankAccountCreateInput(
            accountNumber = accountNumber,
            accountName = accountName,
            bankCode = bankCode,
            bankId = bankId,
            countryCode = countryCode,
            classification = Optional.presentIfNotNull(classification),
            typeEnum = Optional.presentIfNotNull(typeEnum),
            spamScore = Optional.presentIfNotNull(spamScore),
            verified = Optional.presentIfNotNull(verified)
        )
        return apolloClient
            .mutation(CreateBankAccountBlacklistMutation(input))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}
