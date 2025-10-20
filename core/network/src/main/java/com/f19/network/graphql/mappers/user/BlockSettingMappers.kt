package com.f19.network.graphql.mappers.user

import com.f19.model.response.SettingBlockData
import com.f19.model.response.SettingBlockResponse
import com.f19.network.user.graphql.GetMyBlockSettingsQuery
import com.f19.network.user.graphql.UpdateMyBlockSettingsMutation

/**
 * Maps GetMyBlockSettings GraphQL query response to SettingBlockResponse
 *
 * This mapper converts the GraphQL response from the myBlockSettings query
 * to the domain entity used throughout the app, matching the existing REST API structure.
 *
 * Note: GraphQL doesn't return the wrapper fields (code, message, success) in the response.
 * These are provided as defaults since GraphQL handles errors through its errors field.
 */
fun GetMyBlockSettingsQuery.Data.toDomainEntity(): SettingBlockResponse {
    val blockSettingsData = this.myBlockSettings?.toDomainEntity()
    return SettingBlockResponse(
        code = 200, // GraphQL successful response
        message = "Success",
        success = true,
        data = blockSettingsData
    )
}

/**
 * Maps MyBlockSettings GraphQL type to SettingBlockData
 */
fun GetMyBlockSettingsQuery.MyBlockSettings.toDomainEntity(): SettingBlockData {
    return SettingBlockData(
        id = this.id,
        userId = this.userId,
        protectionLevel = this.protectionLevel,
        blockNonContacts = this.blockNonContacts,
        blockForeignNumbers = this.blockForeignNumbers,
        blockUnknownNumbers = this.blockUnknownNumbers
    )
}

/**
 * Maps UpdateMyBlockSettings mutation response to SettingBlockResponse
 *
 * This mapper converts the GraphQL mutation response to the domain entity
 * used throughout the app, matching the existing REST API structure.
 */
fun UpdateMyBlockSettingsMutation.Data.toDomainEntity(): SettingBlockResponse {
    val blockSettingsData = this.updateMyBlockSettings.toDomainEntity()
    return SettingBlockResponse(
        code = 200, // GraphQL successful response
        message = "Success",
        success = true,
        data = blockSettingsData
    )
}

/**
 * Maps UpdateMyBlockSettings mutation result to SettingBlockData
 */
fun UpdateMyBlockSettingsMutation.UpdateMyBlockSettings.toDomainEntity(): SettingBlockData {
    return SettingBlockData(
        id = this.id,
        userId = this.userId,
        protectionLevel = this.protectionLevel,
        blockNonContacts = this.blockNonContacts,
        blockForeignNumbers = this.blockForeignNumbers,
        blockUnknownNumbers = this.blockUnknownNumbers
    )
}