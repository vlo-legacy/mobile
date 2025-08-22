package com.f19.remote.call.impl

import com.f19.model.SerialType
import com.f19.model.request.BlockBySerialPhoneNumberRequest
import com.f19.model.request.BlockCountriesRequest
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
import com.f19.network.api.CallApi
import com.f19.remote.call.CallRepository
import javax.inject.Inject

class CallRepositoryImpl @Inject constructor(
    private val callApi: CallApi
) : CallRepository {
//    override suspend fun getFavoriteContacts(): GetFavoriteContactsResponse =
//        callApi.getFavoriteContacts()


    override suspend fun getServerPublicKey(request: GetServerPublicKeyRequest): GetServerPublicKeyResponse {
        return  callApi.getServerPublicKey(request)
    }

    override suspend fun getSpamList(
        version: String?,
        appVersion: String,
        protectionLevel: String,
        page: Int,
        size: Int
    ): GetSpamListResponse {
        return callApi.getSpamList(
            version = version,
            appVersion = appVersion,
            protectionLevel = protectionLevel,
            page = page,
            size = size
        )
    }

    override suspend fun viewProfile(phoneNumber:String,view: Boolean): ViewProfileResponse {
        return  callApi.viewProfile(phoneNumber = phoneNumber,view)
    }

    override suspend fun blockBySerialPhoneNumber(
        serialType: SerialType,
        phoneNumberValid: String
    ): BlockBySerialPhoneNumberResponse {
        val request = BlockBySerialPhoneNumberRequest(
            serialType = serialType,
            phoneNumberValid = phoneNumberValid
        )
        return callApi.blockBySerialPhoneNumber(request)
    }

    override suspend fun blockCountries(countryCode: String): BlockCountriesResponse {
        val request = BlockCountriesRequest(countryCode = countryCode)
        return callApi.blockCountries(request)
    }

    override suspend fun deleteBlockCountries(countryCode: String): DeleteBlockCountriesResponse {
        return callApi.deleteBlockCountries(countryCode)
    }

    override suspend fun deleteBlockBySerialPhoneNumber(serialId: String): DeleteBlockBySerialPhoneNumberResponse {
        return callApi.deleteBlockBySerialPhoneNumber(serialId)
    }

    override suspend fun getProfileByUserId(userId: String): GetProfileByUserIdResponse {
        return callApi.getProfileByUserId(userId)
    }

}