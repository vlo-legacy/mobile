package com.f19.domain.usecase.call.impl

import android.util.Log
import com.f19.domain.usecase.call.GetSpamListUseCase
import com.f19.local.repository.BlockContactRepository
import com.f19.model.BlockContact
import com.f19.remote.call.CallRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class GetSpamListImpl @Inject constructor(
    private val repo: CallRepository,
    private val blockRepo: BlockContactRepository,
) : GetSpamListUseCase {
    override suspend fun execute(
        version: String?,
        appVersion: String,
        protectionLevel: String,
        page: Int,
        size: Int,
    ) = repo.getSpamList(version, appVersion, protectionLevel, page, size)

    override suspend fun saveSpamList(blockContacts: List<BlockContact>) {
        try {
            blockRepo.saveAllBlockContact(blockContacts)
        } catch (e: Exception) {
            Log.d("hahshsh", e.toString())
        }
    }

    override suspend fun getSpamList(): Result<List<BlockContact>> {
        return try {
            val list = blockRepo.getAllBlockContact().firstOrNull() ?: emptyList()
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}