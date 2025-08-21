package com.f19.domain.usecase.search

import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.remote.search.SearchRepository

interface GetProfilesBasicInfoUseCase {
    suspend fun execute(phoneNumbers: List<String>): Result<GetProfilesBasicInfoResponse>
}
