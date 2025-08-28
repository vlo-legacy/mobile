package com.f19.domain.usecase.user.impl

import androidx.paging.PagingData
import com.f19.domain.usecase.user.GetSearchedUsersUseCase
import com.f19.model.response.Viewer
import com.f19.remote.user.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSearchedUsersUseCaseImpl @Inject constructor(
    private val repo: UserRepository
) : GetSearchedUsersUseCase {

    override operator fun invoke(): Flow<PagingData<Viewer>> = repo.getSearchedUserPaginated()
}