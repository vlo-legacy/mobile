package com.f19.domain.usecase.user.impl

import com.f19.local.repository.UserSettingLocalRepository
import com.f19.model.UserSetting
import com.f19.model.common.Resource
import com.f19.model.common.onSuccess
import com.f19.model.request.SubmitLoginRequest
import com.f19.model.response.SubmitLoginDomainEntity
import com.f19.remote.user.UserRepository
import javax.inject.Inject

class SubmitLoginFlowUseCase @Inject constructor(
    private val repo: UserRepository,
    private val userSettingRepository: UserSettingLocalRepository
) {
    suspend fun execute(request: SubmitLoginRequest): Resource<SubmitLoginDomainEntity> {
        return repo.submitLoginFlow(request)
            .onSuccess {
                val userSetting = UserSetting(
                    userId = it.session.identity.id,
                    sessionToken = it.sessionToken,
                    phoneNumber = request.identifier)

                userSettingRepository.saveUserSetting(userSetting)
            }
    }
}