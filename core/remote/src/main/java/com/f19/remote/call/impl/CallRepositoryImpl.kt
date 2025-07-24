package com.f19.remote.call.impl

import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetFavoriteContactsResponse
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
        version: String,
        appVersion: String,
        page: Int,
        size: Int
    ): GetSpamListResponse {
        return callApi.getSpamList(
            version = version,
            appVersion = appVersion,
            page = page,
            size = size
        )
    }

    override suspend fun viewProfile(phoneNumber:String): ViewProfileResponse {
        return  callApi.viewProfile(phoneNumber = phoneNumber)
    }

}