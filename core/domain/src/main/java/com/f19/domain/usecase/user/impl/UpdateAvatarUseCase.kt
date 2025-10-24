package com.f19.domain.usecase.user.impl

import com.f19.model.common.Resource
import com.f19.model.response.UpdateAvatarDomainEntity
import com.f19.remote.user.UserRepository
import java.io.File
import javax.inject.Inject

class UpdateAvatarUseCase @Inject constructor(
    private val repo: UserRepository
)  {
     suspend fun execute(
        imageFile: File,
        name: String,
        phoneNumber: String
    ): Resource<UpdateAvatarDomainEntity> {
        return repo.updateAvatar(imageFile, name, phoneNumber)
    }
}