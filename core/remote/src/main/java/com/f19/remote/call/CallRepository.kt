package com.f19.remote.call

import com.f19.model.SerialType
import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.BlockBySerialPhoneNumberResponse
import com.f19.model.response.BlockCountriesResponse
import com.f19.model.response.DeleteBlockBySerialPhoneNumberResponse
import com.f19.model.response.DeleteBlockCountriesResponse
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.GetProfileByUserIdResponse
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.model.response.GetSpamListResponse
import com.f19.model.response.ViewProfileResponse

interface CallRepository {
//    suspend fun getFavoriteContacts(): GetFavoriteContactsResponse

    suspend fun getServerPublicKey(request: GetServerPublicKeyRequest): GetServerPublicKeyResponse

    suspend fun getSpamList(
        version: String?,
        appVersion: String,
        protectionLevel: String,
        page: Int,
        size: Int
    ): GetSpamListResponse

    suspend fun viewProfile(phoneNumber:String,view: Boolean): ViewProfileResponse

    suspend fun blockBySerialPhoneNumber(
        serialType: SerialType,
        phoneNumberValid: String
    ): BlockBySerialPhoneNumberResponse

    suspend fun blockCountries(countryCode: String): BlockCountriesResponse

    suspend fun deleteBlockCountries(countryCode: String): DeleteBlockCountriesResponse

    suspend fun deleteBlockBySerialPhoneNumber(serialId: String): DeleteBlockBySerialPhoneNumberResponse

    suspend fun getProfileByUserId(userId: String): GetProfileByUserIdResponse
}