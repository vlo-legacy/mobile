package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.CreateNotSpamFeedbackRequest
import com.f19.model.request.CreatePhoneReportRequest
import com.f19.model.response.NotSpamFeedbackDomainEntity
import com.f19.model.response.PhoneReportCountDomainEntity
import com.f19.model.response.PhoneReportMeDomainEntity
import com.f19.model.response.PhoneReportsDomainEntity
import com.f19.network.BuildConfig as NetworkBuildConfig
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.report.toDomainEntity
import com.f19.network.report.graphql.CreatePhoneReportMutation
import com.f19.network.report.graphql.GetNotSpamFeedbacksQuery
import com.f19.network.report.graphql.GetPhoneReportsCountQuery
import com.f19.network.report.graphql.GetPhoneReportsQuery
import com.f19.network.report.graphql.MyPhoneReportQuery
import com.f19.network.report.graphql.SubmitNotSpamFeedbackMutation
import com.f19.network.report.graphql.type.CreatePhoneNotSpamFeedbackInput
import com.f19.network.report.graphql.type.CreatePhoneReportInput
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GraphQL API for Report Service
 *
 * Provides phone spam reporting and "not spam" feedback functionality using GraphQL.
 * This class handles operations for creating reports, querying report counts,
 * and managing spam feedback.
 *
 * Base endpoint: /report/graphql
 */
@Singleton
class ReportGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}/report/graphql")
        .build()

    /**
     * Create a phone spam report
     *
     * **GraphQL equivalent of:** `ContactVloApi.createPhoneReport()`
     *
     * @param phone Phone number being reported
     * @param request Report details including annoyance code, suggest name, report type, description
     * @return Resource<Unit> indicating success/failure
     */
    suspend fun createPhoneReport(
        phone: String,
        request: CreatePhoneReportRequest
    ): Resource<Unit> {
        val input = CreatePhoneReportInput(
            annoyanceCode = Optional.presentIfNotNull(request.annoyanceCode),
            suggestName = request.suggestName,
            reportType = request.reportType,
            description = Optional.presentIfNotNull(request.description)
        )

        return apolloClient
            .mutation(CreatePhoneReportMutation(phone, input))
            .executeAsResource()
            .map { }
    }

    /**
     * Get paginated list of reports for a phone number
     *
     * **GraphQL equivalent of:** `ContactVloApi.getPhoneReports()`
     *
     * @param phone Phone number to get reports for
     * @param page Page number (0-indexed)
     * @param pageSize Number of items per page
     * @return Resource<PhoneReportsDomainEntity> containing reports list with pagination
     */
    suspend fun getPhoneReports(
        phone: String,
        page: Int,
        pageSize: Int
    ): Resource<PhoneReportsDomainEntity> {
        return apolloClient
            .query(
                GetPhoneReportsQuery(
                    phone = phone,
                    page = Optional.presentIfNotNull(page),
                    pageSize = Optional.presentIfNotNull(pageSize)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Get count of reports for a phone number
     *
     * **GraphQL equivalent of:** `ContactVloApi.getPhoneReportCount()`
     *
     * @param phone Phone number to get report count for
     * @return Resource<PhoneReportCountDomainEntity> containing total number of reports
     */
    suspend fun getPhoneReportsCount(phone: String): Resource<PhoneReportCountDomainEntity> {
        return apolloClient
            .query(GetPhoneReportsCountQuery(phone))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Submit "not spam" feedback for a phone number
     *
     * **GraphQL equivalent of:** `ContactVloApi.createNotSpamFeedback()`
     *
     * @param phone Phone number to submit feedback for
     * @param request Feedback details including reason and description
     * @return Resource<Unit> indicating success/failure
     */
    suspend fun createNotSpamFeedback(
        phone: String,
        request: CreateNotSpamFeedbackRequest
    ): Resource<Unit> {
        val input = CreatePhoneNotSpamFeedbackInput(
            reason = request.reason,
            description = Optional.presentIfNotNull(request.description)
        )

        return apolloClient
            .mutation(SubmitNotSpamFeedbackMutation(phone, input))
            .executeAsResource()
            .map { }
    }

    /**
     * Get "not spam" feedbacks for a phone number
     *
     * **GraphQL equivalent of:** `CallApi.getNotSpamFeedback()`
     *
     * Returns the first feedback entry if available (mimicking REST behavior
     * which returns single feedback for current user)
     *
     * @param phone Phone number to get feedbacks for
     * @param page Page number (default 0)
     * @param pageSize Number of items per page (default 1)
     * @return Resource<NotSpamFeedbackDomainEntity> containing feedback data
     */
    suspend fun getNotSpamFeedbacks(
        phone: String,
        page: Int = 0,
        pageSize: Int = 1
    ): Resource<NotSpamFeedbackDomainEntity> {
        return apolloClient
            .query(
                GetNotSpamFeedbacksQuery(
                    phone = phone,
                    page = Optional.presentIfNotNull(page),
                    pageSize = Optional.presentIfNotNull(pageSize)
                )
            )
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Get current user's report for a phone number
     *
     * **GraphQL equivalent of:** `ContactVloApi.getMyPhoneReport()`
     *
     * Returns the current user's report for the specified phone number if it exists.
     *
     * @param phone Phone number to get report for
     * @return Resource<PhoneReportMeDomainEntity> containing the user's report
     */
    suspend fun getMyPhoneReport(phone: String): Resource<PhoneReportMeDomainEntity> {
        return apolloClient
            .query(MyPhoneReportQuery(phone))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }
}
