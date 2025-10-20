package com.f19.network.graphql.mappers.user

import com.f19.network.user.graphql.GetMyPreferencesQuery
import com.f19.network.user.graphql.UpdateMyPreferencesMutation

/**
 * Mappers for user preferences GraphQL operations
 *
 * Note: Since there's no specific preferences response in the domain model,
 * these mappers will return the raw GraphQL data. Consumers should handle
 * the UserPreferences type directly or create domain entities as needed.
 */

/**
 * Extension to get UserPreferences from GetMyPreferences query
 */
fun GetMyPreferencesQuery.Data.getPreferences() = this.myPreferences

/**
 * Extension to get UserPreferences from UpdateMyPreferences mutation
 */
fun UpdateMyPreferencesMutation.Data.getPreferences() = this.updateMyPreferences
