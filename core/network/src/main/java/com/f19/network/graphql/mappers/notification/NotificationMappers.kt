package com.f19.network.graphql.mappers.notification

import com.f19.model.response.NotificationDomainEntity
import com.f19.network.notification.graphql.GetMyNotificationPreferencesQuery
import com.f19.network.notification.graphql.UpdateNotificationPreferencesMutation

/**
 * Maps GetMyNotificationPreferences GraphQL query response to NotificationDomainEntity
 *
 * This mapper converts the GraphQL response from the notifyPreference query
 * to the domain entity used throughout the app, matching the existing REST API structure.
 *
 * Note: GraphQL doesn't return the wrapper fields (code, message, success) in the response.
 * These are provided as defaults since GraphQL handles errors through its errors field.
 */
fun GetMyNotificationPreferencesQuery.Data.toDomainEntity(): NotificationDomainEntity {
    val preference = this.notifyPreference
    return NotificationDomainEntity(
        data = if (preference != null) {
            "viewMe:${preference.viewMeNotifications},searchMe:${preference.searchMeNotifications}"
        } else {
            ""
        },
        code = 200, // GraphQL successful response
        message = "Success",
        success = true
    )
}

/**
 * Maps UpdateNotificationPreferences mutation response to NotificationDomainEntity
 *
 * This mapper converts the GraphQL mutation response to the domain entity
 * used throughout the app, matching the existing REST API structure.
 */
fun UpdateNotificationPreferencesMutation.Data.toDomainEntity(): NotificationDomainEntity {
    val preference = this.updateNotifyPreference
    return NotificationDomainEntity(
        data = "viewMe:${preference.viewMeNotifications},searchMe:${preference.searchMeNotifications}",
        code = 200,
        message = "Success",
        success = true
    )
}
