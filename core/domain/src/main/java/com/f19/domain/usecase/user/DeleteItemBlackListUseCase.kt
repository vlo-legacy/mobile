package com.f19.domain.usecase.user

import com.f19.model.response.BaseResponse
import com.f19.model.response.BlackListResponse
import com.f19.model.response.UpdateAvatarResponse
import com.f19.model.response.ViewerResponse

interface DeleteItemBlackListUseCase {
    suspend fun execute(id: String): Result<UpdateAvatarResponse>
}