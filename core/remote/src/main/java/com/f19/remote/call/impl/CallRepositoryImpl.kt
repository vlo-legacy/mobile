package com.f19.remote.call.impl

import com.f19.model.SerialType
import com.f19.model.common.Resource
import com.f19.model.common.map
import com.f19.model.request.BlockBySerialPhoneNumberRequest
import com.f19.model.request.BlockCountriesRequest
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.BlockBySerialPhoneNumberDomainEntity
import com.f19.model.response.GetBlockedCountriesDomainEntity
import com.f19.model.response.GetBlockedSerialPhoneNumbersDomainEntity
import com.f19.model.response.GetGivenNameDomainEntity
import com.f19.model.response.NotSpamFeedbackDomainEntity
import com.f19.model.response.toDomainEntity
import com.f19.network.api.CallApi
import com.f19.network.graphql.api.ReportGraphQLApi
import com.f19.network.graphql.api.UserGraphQLApi
import com.f19.remote.call.CallRepository
import javax.inject.Inject

class CallRepositoryImpl @Inject constructor(
    private val callApi: CallApi,
    private val userGraphQLApi: UserGraphQLApi,
    private val reportGraphQLApi: ReportGraphQLApi,
) : CallRepository {
    override suspend fun getServerPublicKey(request: GetServerPublicKeyRequest) =
        callApi.getServerPublicKey(request).map { it.toDomainEntity() }

    override suspend fun getSpamList(
        version: String?,
        appVersion: String,
        protectionLevel: String,
        page: Int,
        size: Int,
    ) = callApi.getSpamList(
        version = version,
        appVersion = appVersion,
        protectionLevel = protectionLevel,
        page = page,
        size = size
    ).map { it.toDomainEntity() }

    override suspend fun viewProfile(phoneNumber: String, view: Boolean) =
        userGraphQLApi.getProfileByPhone(phoneNumber)

    override suspend fun blockBySerialPhoneNumber(
        serialType: SerialType,
        phoneNumberValid: String,
    ): Resource<BlockBySerialPhoneNumberDomainEntity> {
        val request = BlockBySerialPhoneNumberRequest(
            serialType = serialType,
            phoneNumberValid = phoneNumberValid
        )
        return callApi.blockBySerialPhoneNumber(request).map { it.toDomainEntity() }
    }

    override suspend fun blockCountries(countryCode: String): Resource<Unit> {
        val request = BlockCountriesRequest(countryCode = countryCode)
        return callApi.blockCountries(request)
    }

    override suspend fun deleteBlockCountries(countryCode: String) = callApi.deleteBlockCountries(countryCode)

    override suspend fun deleteBlockBySerialPhoneNumber(serialId: String) = callApi.deleteBlockBySerialPhoneNumber(serialId)

    override suspend fun getProfileByUserId(userId: String) =
        userGraphQLApi.getProfileByUserId(userId)

    override suspend fun getGivenName(phoneNumber: String) =
        callApi.getGivenName(phoneNumber).map { it.toDomainEntity() }

    override suspend fun getBlockedCountries(page: Int, size: Int) =
        callApi.getBlockedCountries(page, size).map { it.toDomainEntity() }

    override suspend fun getBlockedSerialPhoneNumbers(page: Int, size: Int) =
        callApi.getBlockedSerialPhoneNumbers(page, size).map { it.toDomainEntity() }

    override suspend fun getNotSpamFeedback(phoneNumber: String): Resource<NotSpamFeedbackDomainEntity> =
        reportGraphQLApi.getNotSpamFeedbacks(phoneNumber)

}