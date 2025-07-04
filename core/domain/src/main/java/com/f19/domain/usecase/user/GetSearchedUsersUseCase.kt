package com.f19.domain.usecase.user

import com.f19.model.request.CheckPhoneRequest
import com.f19.model.request.CreateNameRequest
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.request.UpdateProfileRequest
import com.f19.model.response.BaseResponse
import com.f19.model.response.CreateNameResponse
import com.f19.model.response.SettingBlockResponse
import com.f19.model.response.SocialMediaResponse
import com.f19.model.response.UpdateAvatarResponse
import com.f19.model.response.UserProfileResponse
import com.f19.model.response.ViewerResponse
import java.io.File

interface GetSearchedUsersUseCase {
    suspend fun execute(page: Int, pageSize: Int): Result<ViewerResponse>
}