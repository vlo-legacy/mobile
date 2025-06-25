package com.f19.remote.call.impl

import com.f19.model.response.GetFavoriteContactsResponse
import com.f19.network.api.CallApi
import com.f19.remote.call.CallRepository
import javax.inject.Inject

class CallRepositoryImpl @Inject constructor(
    private val callApi: CallApi
) : CallRepository {
    override suspend fun getFavoriteContacts(): GetFavoriteContactsResponse =
        callApi.getFavoriteContacts()

}