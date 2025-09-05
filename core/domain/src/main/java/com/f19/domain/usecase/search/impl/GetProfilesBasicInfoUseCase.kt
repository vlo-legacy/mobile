package com.f19.domain.usecase.search.impl

import com.f19.model.common.Resource
import com.f19.model.common.UnknownException
import com.f19.model.response.GetProfilesBasicInfoResponse
import com.f19.remote.search.SearchRepository
import javax.inject.Inject

class GetProfilesBasicInfoUseCase @Inject constructor(
    private val searchRepository: SearchRepository,
) {
    suspend operator fun invoke(phoneNumbers: List<String>): Resource<GetProfilesBasicInfoResponse> {
        if (phoneNumbers.isEmpty()) {
            return Resource.error(UnknownException(message = "Phone numbers list cannot be empty", requestUrl = "", error = null))
        }

        if (phoneNumbers.size > 100) {
            return Resource.error(UnknownException(message = "Phone numbers list cannot exceed 100 items", requestUrl = "", error = null))
        }
        return searchRepository.getProfilesBasicInfo(phoneNumbers)
    }
}
