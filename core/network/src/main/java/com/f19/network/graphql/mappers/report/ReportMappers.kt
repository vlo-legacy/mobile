package com.f19.network.graphql.mappers.report

import com.f19.model.response.NotSpamFeedbackContentDomainEntity
import com.f19.model.response.NotSpamFeedbackDomainEntity
import com.f19.model.response.PhoneReportCountDataDomainEntity
import com.f19.model.response.PhoneReportCountDomainEntity
import com.f19.model.response.PhoneReportItemDomainEntity
import com.f19.model.response.PhoneReportMeDataDomainEntity
import com.f19.model.response.PhoneReportMeDomainEntity
import com.f19.model.response.PhoneReportsDataDomainEntity
import com.f19.model.response.PhoneReportsDomainEntity
import com.f19.network.report.graphql.GetNotSpamFeedbacksQuery
import com.f19.network.report.graphql.GetPhoneReportsCountQuery
import com.f19.network.report.graphql.GetPhoneReportsQuery
import com.f19.network.report.graphql.MyPhoneReportQuery

/**
 * Maps GetPhoneReports GraphQL response to domain entity
 */
fun GetPhoneReportsQuery.Data.toDomainEntity(): PhoneReportsDomainEntity {
    return PhoneReportsDomainEntity(
        data = this.phoneReports.toDataDomainEntity(),
        code = 200,
        message = "Success",
        success = true
    )
}

/**
 * Maps PhoneReportConnection to PhoneReportsDataDomainEntity
 */
fun GetPhoneReportsQuery.PhoneReports.toDataDomainEntity(): PhoneReportsDataDomainEntity {
    return PhoneReportsDataDomainEntity(
        content = this.reports.map { it.toDomainEntity() },
        total = this.total,
        page = this.page,
        size = this.size,
        totalPages = this.totalPages
    )
}

/**
 * Maps PhoneReport to PhoneReportItemDomainEntity
 */
fun GetPhoneReportsQuery.Report.toDomainEntity(): PhoneReportItemDomainEntity {
    return PhoneReportItemDomainEntity(
        id = this.id,
        phone = this.phone,
        suggestName = this.suggestName,
        reportType = this.reportType,
        description = this.description,
        reporterUserId = this.reporterUserId,
        createdAt = this.createdAt.toString(),
        annoyanceCode = this.annoyanceLevelId.orEmpty(),
        annoyanceSeverity = 0 // Not available in GraphQL
    )
}

/**
 * Maps GetNotSpamFeedbacks GraphQL response to domain entity
 */
fun GetNotSpamFeedbacksQuery.Data.toDomainEntity(): NotSpamFeedbackDomainEntity {
    val feedbacks = this.notSpamFeedbacks.feedbacks
    return NotSpamFeedbackDomainEntity(
        content = if (feedbacks.isNotEmpty()) feedbacks.first().toDomainEntity() else null
    )
}

/**
 * Maps PhoneNotSpamFeedback to NotSpamFeedbackContentDomainEntity
 */
fun GetNotSpamFeedbacksQuery.Feedback.toDomainEntity(): NotSpamFeedbackContentDomainEntity {
    return NotSpamFeedbackContentDomainEntity(
        id = this.id,
        phone = this.phone,
        reason = this.reason,
        description = this.description,
        userId = this.userId,
        createdAt = this.createdAt.toString()
    )
}

/**
 * Maps GetPhoneReportsCount GraphQL response to domain entity
 */
fun GetPhoneReportsCountQuery.Data.toDomainEntity(): PhoneReportCountDomainEntity {
    return PhoneReportCountDomainEntity(
        data = PhoneReportCountDataDomainEntity(content = this.phoneReportsCount),
        code = 200,
        message = "Success",
        success = true
    )
}

/**
 * Maps MyPhoneReport GraphQL response to domain entity
 */
fun MyPhoneReportQuery.Data.toDomainEntity(): PhoneReportMeDomainEntity {
    return PhoneReportMeDomainEntity(
        data = PhoneReportMeDataDomainEntity(
            content = this.myPhoneReport?.toDomainEntity()
        ),
        code = 200,
        message = "Success",
        success = true
    )
}

/**
 * Maps MyPhoneReport GraphQL PhoneReport to PhoneReportItemDomainEntity
 */
fun MyPhoneReportQuery.MyPhoneReport.toDomainEntity(): PhoneReportItemDomainEntity {
    return PhoneReportItemDomainEntity(
        id = this.id,
        phone = this.phone,
        suggestName = this.suggestName,
        reportType = this.reportType,
        description = this.description,
        reporterUserId = this.reporterUserId,
        createdAt = this.createdAt.toString(),
        annoyanceCode = this.annoyanceLevelId.orEmpty(),
        annoyanceSeverity = 0 // Not available in GraphQL
    )
}
