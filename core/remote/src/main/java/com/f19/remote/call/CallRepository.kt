package com.f19.remote.call

import com.f19.model.request.GetServerPublicKeyRequest
import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.model.response.GetServerPublicKeyResponse
import com.f19.model.response.GetSpamListResponse
import com.f19.model.response.ViewProfileResponse

interface CallRepository {
//    suspend fun getFavoriteContacts(): GetFavoriteContactsResponse

    suspend fun getServerPublicKey(request: GetServerPublicKeyRequest): GetServerPublicKeyResponse

    suspend fun getSpamList(
        version: String,
        appVersion: String,
        page: Int,
        size: Int
    ): GetSpamListResponse

    suspend fun viewProfile(phoneNumber:String): ViewProfileResponse
}