package com.f19.domain.usecase.user.impl

import com.f19.domain.di.ErrorMessages
import com.f19.domain.di.ErrorUtils
import com.f19.model.common.Resource
import com.f19.model.request.UpdateBlockSettingRequest
import com.f19.model.response.SettingBlockEntity
import com.f19.model.response.SettingBlockResponse
import com.f19.remote.user.UserRepository
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Status
import retrofit2.HttpException
import javax.inject.Inject

class UpdateBlockSettingUseCase @Inject constructor(
    private val repo: UserRepository
) {
     suspend fun execute(request: UpdateBlockSettingRequest): Resource<SettingBlockEntity> {
        return repo.updateBlockSetting(request)
    }
}