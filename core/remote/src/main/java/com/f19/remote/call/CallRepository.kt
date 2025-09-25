package com.f19.remote.call

import com.f19.model.SerialType
import com.f19.model.common.Resource
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.BlockBySerialPhoneNumberDomainEntity
import com.f19.model.response.GetBlockedCountriesDomainEntity
import com.f19.model.response.GetBlockedSerialPhoneNumbersDomainEntity
import com.f19.model.response.GetGivenNameDomainEntity
import com.f19.model.response.ProfileByUserIdDomainEntity
import com.f19.model.response.ServerPublicKeyDomainEntity
import com.f19.model.response.SpamListDomainEntity
import com.f19.model.response.ViewProfileDomainEntity
import com.f19.model.response.NotSpamFeedbackDomainEntity

interface CallRepository {
    suspend fun getServerPublicKey(request: GetServerPublicKeyRequest): Resource<ServerPublicKeyDomainEntity>

    suspend fun getSpamList(
        version: String?,
        appVersion: String,
        protectionLevel: String,
        page: Int,
        size: Int,
    ): Resource<SpamListDomainEntity>

    suspend fun viewProfile(phoneNumber: String, view: Boolean): Resource<ViewProfileDomainEntity>

    suspend fun blockBySerialPhoneNumber(
        serialType: SerialType,
        phoneNumberValid: String,
    ): Resource<BlockBySerialPhoneNumberDomainEntity>

    suspend fun blockCountries(countryCode: String): Resource<Unit>

    suspend fun deleteBlockCountries(countryCode: String): Resource<Unit>

    suspend fun deleteBlockBySerialPhoneNumber(serialId: String): Resource<Unit>

    suspend fun getProfileByUserId(userId: String): Resource<ProfileByUserIdDomainEntity>

    suspend fun getGivenName(phoneNumber: String): Resource<GetGivenNameDomainEntity>

    suspend fun getBlockedCountries(page: Int, size: Int): Resource<GetBlockedCountriesDomainEntity>

    suspend fun getBlockedSerialPhoneNumbers(page: Int, size: Int): Resource<GetBlockedSerialPhoneNumbersDomainEntity>

    suspend fun getNotSpamFeedback(phoneNumber: String): Resource<NotSpamFeedbackDomainEntity>
}