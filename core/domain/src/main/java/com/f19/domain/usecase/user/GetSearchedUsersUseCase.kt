package com.f19.domain.usecase.user

import androidx.paging.PagingData
import com.f19.model.response.Viewer
import kotlinx.coroutines.flow.Flow

interface GetSearchedUsersUseCase {
    operator fun invoke(): Flow<PagingData<Viewer>>
}