package com.f19.domain.usecase.call.impl

import com.f19.local.model.BlockBySerialEntity
import com.f19.local.repository.BlockBySerialLocalRepository
import com.f19.model.response.BlockedSerialPhoneNumberItemDomainEntity
import com.f19.remote.call.CallRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetBlockedSerialPhoneNumbersUseCase @Inject constructor(
    private val repo: CallRepository,
    private val localRepository: BlockBySerialLocalRepository
) {
    suspend operator fun invoke(page: Int, size: Int) = repo.getBlockedSerialPhoneNumbers(page, size)
    
    /**
     * Lấy Flow để lắng nghe thay đổi blocked serial phone numbers từ local database
     */
    fun getBlockedSerialPhoneNumbersFlow(): Flow<List<BlockBySerialEntity>?> {
        return localRepository.getAllSerials()
//            .map { entities ->
//            entities?.map { entity ->
//                entity.toDomainEntity()
//            }
//        }
    }
}

/**
 * Extension function để chuyển đổi BlockBySerialEntity sang BlockedSerialPhoneNumberItemDomainEntity
 */
//private fun BlockBySerialEntity.toDomainEntity(): BlockedSerialPhoneNumberItemDomainEntity {
//    return BlockedSerialPhoneNumberItemDomainEntity(
//        id = this.id,
//        serialType = this.serialType,
//        phoneNumberValid = this.blockValue,
//        createdAt = this.createdAt.toString(),
//
//    )
//}
