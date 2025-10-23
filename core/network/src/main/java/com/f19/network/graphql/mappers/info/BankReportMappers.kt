package com.f19.network.graphql.mappers.info

import com.f19.model.response.CountBankAccountReportDomainEntity
import com.f19.model.response.ReportedBankAccountDomainEntity
import com.f19.network.info.graphql.CreateBankAccountBlacklistMutation
import com.f19.network.info.graphql.GetBankAccountCountQuery
import com.f19.network.info.graphql.GetBankAccountQuery
import com.f19.network.info.graphql.GetBankAccountReportsQuery
import com.f19.network.info.graphql.GetBankAccountsQuery

/**
 * Mappers for bank report GraphQL operations
 *
 * Maps bank report GraphQL query responses to domain entities
 */

/**
 * Maps GetBankAccount response to ReportedBankAccountDomainEntity
 */
fun GetBankAccountQuery.Data.toDomainEntity(): ReportedBankAccountDomainEntity {
    return this.bankAccount?.toBankAccountDomainEntity() ?: ReportedBankAccountDomainEntity(
        accountName = "",
        accountNumber = "",
        bankCode = "",
        bankId = "",
        bankImageUrl = "",
        bankName = "",
        createdAt = "",
        id = "",
        classification = ReportedBankAccountDomainEntity.Classification.UNKNOW,
        countryCode = "vn",
        isReported = false,
        verified = false
    )
}

/**
 * Maps GetBankAccountReports response to list of ReportedBankAccountDomainEntity
 */
fun GetBankAccountReportsQuery.Data.toDomainEntityList(): List<ReportedBankAccountDomainEntity> {
    return this.bankAccountReports?.data?.mapNotNull { it?.toBankAccountDomainEntity() }.orEmpty()
}

/**
 * Maps GetBankAccounts response to list of ReportedBankAccountDomainEntity
 */
fun GetBankAccountsQuery.Data.toDomainEntityList(): List<ReportedBankAccountDomainEntity> {
    return this.bankAccounts?.data?.mapNotNull { it?.toBankAccountDomainEntity() }.orEmpty()
}

/**
 * Maps GetBankAccountCount response to CountBankAccountReportDomainEntity
 */
fun GetBankAccountCountQuery.Data.toDomainEntity(): CountBankAccountReportDomainEntity {
    return CountBankAccountReportDomainEntity(count = this.bankAccountCount ?: 0)
}

/**
 * Maps CreateBankAccountBlacklist mutation response to ReportedBankAccountDomainEntity
 */
fun CreateBankAccountBlacklistMutation.Data.toDomainEntity(): ReportedBankAccountDomainEntity {
    return this.createBankAccountBlacklistSimple?.toBankAccountDomainEntity() ?: ReportedBankAccountDomainEntity(
        accountName = "",
        accountNumber = "",
        bankCode = "",
        bankId = "",
        bankImageUrl = "",
        bankName = "",
        createdAt = "",
        id = "",
        classification = ReportedBankAccountDomainEntity.Classification.UNKNOW,
        countryCode = "vn",
        isReported = true,
        verified = false
    )
}

/**
 * Maps GraphQL BankAccount to ReportedBankAccountDomainEntity
 */
private fun GetBankAccountQuery.BankAccount.toBankAccountDomainEntity(): ReportedBankAccountDomainEntity {
    return ReportedBankAccountDomainEntity(
        id = this.id.orEmpty(),
        accountNumber = this.accountNumber.orEmpty(),
        accountName = this.accountName.orEmpty(),
        bankId = this.bankId.orEmpty(),
        bankCode = this.bankCode.orEmpty(),
        bankName = "", // Not available in GraphQL, would need separate query to banks table
        bankImageUrl = "", // Not available in GraphQL
        classification = parseClassification(this.classification),
        countryCode = this.countryCode.orEmpty(),
        createdAt = this.createdAt?.toString().orEmpty(),
        isReported = true, // If it exists in the database, it's reported
        verified = this.verified ?: false
    )
}

/**
 * Maps GraphQL BankAccount from GetBankAccountReports to ReportedBankAccountDomainEntity
 */
private fun GetBankAccountReportsQuery.Data1.toBankAccountDomainEntity(): ReportedBankAccountDomainEntity {
    return ReportedBankAccountDomainEntity(
        id = this.id.orEmpty(),
        accountNumber = this.accountNumber.orEmpty(),
        accountName = this.accountName.orEmpty(),
        bankId = this.bankId.orEmpty(),
        bankCode = this.bankCode.orEmpty(),
        bankName = "",
        bankImageUrl = "",
        classification = parseClassification(this.classification),
        countryCode = this.countryCode.orEmpty(),
        createdAt = this.createdAt?.toString().orEmpty(),
        isReported = true,
        verified = this.verified ?: false
    )
}

/**
 * Maps GraphQL BankAccount from GetBankAccounts to ReportedBankAccountDomainEntity
 */
private fun GetBankAccountsQuery.Data1.toBankAccountDomainEntity(): ReportedBankAccountDomainEntity {
    return ReportedBankAccountDomainEntity(
        id = this.id.orEmpty(),
        accountNumber = this.accountNumber.orEmpty(),
        accountName = this.accountName.orEmpty(),
        bankId = this.bankId.orEmpty(),
        bankCode = this.bankCode.orEmpty(),
        bankName = "",
        bankImageUrl = "",
        classification = parseClassification(this.classification),
        countryCode = this.countryCode.orEmpty(),
        createdAt = this.createdAt?.toString().orEmpty(),
        isReported = true,
        verified = this.verified ?: false
    )
}

/**
 * Maps GraphQL BankAccount from CreateBankAccountBlacklist to ReportedBankAccountDomainEntity
 */
private fun CreateBankAccountBlacklistMutation.CreateBankAccountBlacklistSimple.toBankAccountDomainEntity(): ReportedBankAccountDomainEntity {
    return ReportedBankAccountDomainEntity(
        id = this.id.orEmpty(),
        accountNumber = this.accountNumber.orEmpty(),
        accountName = this.accountName.orEmpty(),
        bankId = this.bankId.orEmpty(),
        bankCode = this.bankCode.orEmpty(),
        bankName = "",
        bankImageUrl = "",
        classification = parseClassification(this.classification),
        countryCode = this.countryCode.orEmpty(),
        createdAt = this.createdAt?.toString().orEmpty(),
        isReported = true,
        verified = this.verified ?: false
    )
}

/**
 * Parses classification string to Classification enum
 */
private fun parseClassification(classification: String?): ReportedBankAccountDomainEntity.Classification {
    return when (classification?.toIntOrNull()) {
        0 -> ReportedBankAccountDomainEntity.Classification.NORMAL
        1 -> ReportedBankAccountDomainEntity.Classification.SPAM
        2 -> ReportedBankAccountDomainEntity.Classification.SCAM
        3 -> ReportedBankAccountDomainEntity.Classification.SUSPICIOUS
        else -> ReportedBankAccountDomainEntity.Classification.UNKNOW
    }
}
