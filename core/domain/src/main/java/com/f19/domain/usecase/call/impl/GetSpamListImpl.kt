package com.f19.domain.usecase.call.impl

import android.util.Log
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.local.repository.BlockContactOffRepository
import com.f19.model.BlockContact
import com.f19.remote.call.CallRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class GetSpamListImpl @Inject constructor(
    private val repo: CallRepository,
) : GetSpamListUseCase {
    override suspend fun execute(
        version: String?,
        appVersion: String,
        protectionLevel: String,
        page: Int,
        size: Int,
    ) = repo.getSpamList(version, appVersion, protectionLevel, page, size)

}