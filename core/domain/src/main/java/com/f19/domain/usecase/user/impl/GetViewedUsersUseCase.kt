package com.f19.domain.usecase.user.impl

import androidx.paging.PagingData
import com.f19.model.response.Viewer
import com.f19.model.response.ViewerItemDomainEntity
import com.f19.remote.user.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetViewedUsersUseCase @Inject constructor(
    private val repo: UserRepository,
) {
    operator fun invoke(): Flow<PagingData<ViewerItemDomainEntity>> = repo.getViewedUserPaginated()
}