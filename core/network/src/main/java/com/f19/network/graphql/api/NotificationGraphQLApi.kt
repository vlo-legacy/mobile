package com.f19.network.graphql.api

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.response.FCMParam
import com.f19.model.response.NotificationDomainEntity
import com.f19.network.BuildConfig as NetworkBuildConfig
import com.f19.network.graphql.executeAsResource
import com.f19.network.graphql.mappers.notification.toDomainEntity
import com.f19.network.notification.graphql.GetMyNotificationPreferencesQuery
import com.f19.network.notification.graphql.SubscribeDeviceMutation
import com.f19.network.notification.graphql.UpdateNotificationPreferencesMutation
import com.f19.network.notification.graphql.type.SubscribeDeviceInput
import com.f19.network.notification.graphql.type.UpdateNotifyPreferenceInput
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GraphQL API for Notification Service
 *
 * This class handles all notification-related GraphQL queries and mutations.
 * Uses Apollo Client to execute operations and wraps results in Resource<T>.
 *
 * Replaces REST API calls from UserApi.kt notification endpoints with GraphQL equivalents.
 *
 * @property apolloClient Apollo GraphQL client instance
 */
@Singleton
class NotificationGraphQLApi @Inject constructor(
    apolloClient: ApolloClient,
) {
    private val apolloClient: ApolloClient = apolloClient
        .newBuilder()
        .serverUrl("${NetworkBuildConfig.BASE_URL}/notification/graphql")
        .build()

    /**
     * Retrieves the current authenticated user's notification preferences
     *
     * **GraphQL equivalent of:** `UserApi.getNotificationSetting()` (if exists)
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @return Resource<NotificationDomainEntity> containing notification preferences
     *         - Resource.Success with NotificationDomainEntity if successful
     *         - Resource.Error with CustomException if failed
     *
     * Example usage:
     * ```kotlin
     * // In repository:
     * override suspend fun getNotificationPreferences(): Resource<NotificationDomainEntity> =
     *     notificationGraphQLApi.getMyNotificationPreferences()
     * ```
     */
    suspend fun getMyNotificationPreferences(): Resource<NotificationDomainEntity> {
        return apolloClient
            .query(GetMyNotificationPreferencesQuery())
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Updates the current authenticated user's notification preferences
     *
     * **GraphQL equivalent of:** `UserApi.updateNotificationSetting()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @param viewMeNotifications Enable/disable "view me" notifications (nullable)
     * @param searchMeNotifications Enable/disable "search me" notifications (nullable)
     * @return Resource<NotificationDomainEntity> containing updated notification preferences
     *         - Resource.Success with NotificationDomainEntity if successful
     *         - Resource.Error with CustomException if failed
     *
     * Example usage:
     * ```kotlin
     * // In repository:
     * override suspend fun updateNotificationSetting(
     *     notificationType: String,
     *     status: String
     * ): Resource<NotificationDomainEntity> =
     *     notificationGraphQLApi.updateNotificationPreferences(
     *         viewMeNotifications = if (notificationType == "VIEW_ME") status == "ON" else null,
     *         searchMeNotifications = if (notificationType == "SEARCH_ME") status == "ON" else null
     *     )
     * ```
     */
    suspend fun updateNotificationPreferences(
        viewMeNotifications: Boolean? = null,
        searchMeNotifications: Boolean? = null
    ): Resource<NotificationDomainEntity> {
        val input = UpdateNotifyPreferenceInput(
            viewMeNotifications = Optional.presentIfNotNull(viewMeNotifications),
            searchMeNotifications = Optional.presentIfNotNull(searchMeNotifications)
        )

        return apolloClient
            .mutation(UpdateNotificationPreferencesMutation(input))
            .executeAsResource()
            .map { it.toDomainEntity() }
    }

    /**
     * Subscribes/registers a device for push notifications
     *
     * **GraphQL equivalent of:** `UserApi.notification()`
     *
     * Requires authentication via X-Identity-Id header (handled by AuthInterceptor).
     *
     * @param fcmParam Device and FCM token information
     * @return Resource<Unit> indicating success or failure
     *         - Resource.Success with Unit if successful
     *         - Resource.Error with CustomException if failed
     *
     * Example usage:
     * ```kotlin
     * // In repository:
     * override suspend fun getNotification(fcmParam: FCMParam): Resource<Unit> =
     *     notificationGraphQLApi.subscribeDevice(fcmParam)
     * ```
     */
    suspend fun subscribeDevice(fcmParam: FCMParam): Resource<Unit> {
        val input = SubscribeDeviceInput(
            sessionId = fcmParam.sessionId,
            deviceId = fcmParam.deviceId,
            deviceName = Optional.presentIfNotNull(fcmParam.deviceName),
            osVersion = Optional.presentIfNotNull(fcmParam.osVersion),
            deviceType = fcmParam.deviceType,
            deviceModel = fcmParam.deviceModel,
            appVersion = fcmParam.appVersion,
            fcmToken = Optional.presentIfNotNull(fcmParam.fcmToken),
            platform = fcmParam.platform
        )

        return apolloClient
            .mutation(SubscribeDeviceMutation(input))
            .executeAsResource()
            .map { }
    }
}
