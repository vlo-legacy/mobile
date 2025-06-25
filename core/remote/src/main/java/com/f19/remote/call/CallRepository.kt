package com.f19.remote.call

import com.f19.model.response.GetFavoriteContactsResponse

interface CallRepository {
    suspend fun getFavoriteContacts(): GetFavoriteContactsResponse
}